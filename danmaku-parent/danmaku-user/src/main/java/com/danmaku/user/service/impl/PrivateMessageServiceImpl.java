package com.danmaku.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.danmaku.common.exception.BusinessException;
import com.danmaku.common.model.dto.ConversationDTO;
import com.danmaku.common.model.dto.PrivateMessageDTO;
import com.danmaku.common.model.dto.UserDTO;
import com.danmaku.common.model.request.SendMessageRequest;
import com.danmaku.common.dubbo.service.UserDubboService;
import com.danmaku.user.entity.PrivateMessage;
import com.danmaku.user.mapper.PrivateMessageMapper;
import com.danmaku.user.service.ConversationService;
import com.danmaku.user.service.PrivateMessageService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PrivateMessageServiceImpl implements PrivateMessageService {

    @Autowired
    private PrivateMessageMapper privateMessageMapper;

    @Autowired
    private ConversationService conversationService;

    @DubboReference(version = "1.0.0", protocol = "dubbo", check = false, timeout = 3000)
    private UserDubboService userDubboService;

    @Override
    @Transactional
    public void sendMessage(Long senderId, SendMessageRequest request) {
        Long receiverId = request.getTargetUserId();

        if (receiverId == null && request.getTargetUsername() != null) {
            UserDTO user = userDubboService.getUserByUsername(request.getTargetUsername());
            if (user == null) {
                throw new BusinessException(404, "用户不存在");
            }
            receiverId = user.getId();
        }

        if (receiverId == null) {
            throw new BusinessException(400, "接收者不存在");
        }

        if (senderId.equals(receiverId)) {
            throw new BusinessException(400, "不能给自己发私信");
        }

        PrivateMessage message = new PrivateMessage();
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(request.getContent());
        message.setIsRead(0);
        message.setCreateTime(LocalDateTime.now());
        privateMessageMapper.insert(message);

        conversationService.createOrUpdateConversation(senderId, receiverId, request.getContent());
    }

    @Override
    public List<ConversationDTO> getConversationList(Long userId, Integer page, Integer size) {
        LambdaQueryWrapper<PrivateMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(PrivateMessage::getSenderId, userId).or().eq(PrivateMessage::getReceiverId, userId));
        wrapper.orderByDesc(PrivateMessage::getCreateTime);
        Page<PrivateMessage> pageInfo = new Page<>(page, size);
        Page<PrivateMessage> result = privateMessageMapper.selectPage(pageInfo, wrapper);

        Map<Long, ConversationDTO> conversationMap = new LinkedHashMap<>();

        for (PrivateMessage msg : result.getRecords()) {
            Long otherUserId = msg.getSenderId().equals(userId) ? msg.getReceiverId() : msg.getSenderId();

            if (conversationMap.containsKey(otherUserId)) {
                continue;
            }

            UserDTO user = userDubboService.getUserById(otherUserId);

            LambdaQueryWrapper<PrivateMessage> countWrapper = new LambdaQueryWrapper<>();
            countWrapper.eq(PrivateMessage::getSenderId, otherUserId)
                       .eq(PrivateMessage::getReceiverId, userId)
                       .eq(PrivateMessage::getIsRead, 0);
            long unreadCount = privateMessageMapper.selectCount(countWrapper);

            LambdaQueryWrapper<PrivateMessage> lastWrapper = new LambdaQueryWrapper<>();
            lastWrapper.and(w -> w.eq(PrivateMessage::getSenderId, userId).eq(PrivateMessage::getReceiverId, otherUserId)
                    .or().eq(PrivateMessage::getSenderId, otherUserId).eq(PrivateMessage::getReceiverId, userId));
            lastWrapper.orderByDesc(PrivateMessage::getCreateTime);
            lastWrapper.last("LIMIT 1");
            PrivateMessage lastMsg = privateMessageMapper.selectOne(lastWrapper);

            ConversationDTO dto = new ConversationDTO();
            dto.setId(otherUserId);
            dto.setUserId(otherUserId);
            dto.setUsername(user != null ? user.getUsername() : "用户" + otherUserId);
            dto.setAvatar(user != null ? user.getAvatar() : null);
            dto.setLastMessage(lastMsg != null ? lastMsg.getContent() : "");
            dto.setLastTime(lastMsg != null ? lastMsg.getCreateTime() : null);
            dto.setUnreadCount((int) unreadCount);

            conversationMap.put(otherUserId, dto);
        }

        return new ArrayList<>(conversationMap.values());
    }

    @Override
    public List<PrivateMessageDTO> getConversationDetail(Long userId, Long otherUserId, Integer page, Integer size) {
        LambdaQueryWrapper<PrivateMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(PrivateMessage::getSenderId, userId).eq(PrivateMessage::getReceiverId, otherUserId)
                .or().eq(PrivateMessage::getSenderId, otherUserId).eq(PrivateMessage::getReceiverId, userId));
        wrapper.orderByAsc(PrivateMessage::getCreateTime);
        Page<PrivateMessage> pageInfo = new Page<>(page, size);
        Page<PrivateMessage> result = privateMessageMapper.selectPage(pageInfo, wrapper);

        Map<Long, UserDTO> userCache = new HashMap<>();

        List<PrivateMessageDTO> dtoList = new ArrayList<>();
        for (PrivateMessage msg : result.getRecords()) {
            PrivateMessageDTO dto = new PrivateMessageDTO();
            BeanUtils.copyProperties(msg, dto);
            dto.setIsMine(msg.getSenderId().equals(userId));

            Long currentUserId = msg.getSenderId();
            UserDTO user = userCache.get(currentUserId);
            if (user == null) {
                user = userDubboService.getUserById(currentUserId);
                userCache.put(currentUserId, user);
            }
            dto.setUsername(user != null ? user.getUsername() : "用户" + currentUserId);
            dto.setAvatar(user != null ? user.getAvatar() : null);

            dtoList.add(dto);
        }

        return dtoList;
    }

    @Override
    public void markAsRead(Long userId, Long otherUserId) {
        LambdaQueryWrapper<PrivateMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PrivateMessage::getSenderId, otherUserId)
               .eq(PrivateMessage::getReceiverId, userId)
               .eq(PrivateMessage::getIsRead, 0);

        PrivateMessage updateMsg = new PrivateMessage();
        updateMsg.setIsRead(1);
        privateMessageMapper.update(updateMsg, wrapper);
    }

    @Override
    @Transactional
    public void deleteConversation(Long userId, Long otherUserId) {
        LambdaQueryWrapper<PrivateMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(PrivateMessage::getSenderId, userId).eq(PrivateMessage::getReceiverId, otherUserId)
                .or().eq(PrivateMessage::getSenderId, otherUserId).eq(PrivateMessage::getReceiverId, userId));
        privateMessageMapper.delete(wrapper);

        conversationService.deleteConversation(userId, otherUserId);
    }

    @Override
    public Long getUnreadCount(Long userId) {
        LambdaQueryWrapper<PrivateMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PrivateMessage::getReceiverId, userId)
               .eq(PrivateMessage::getIsRead, 0);
        return privateMessageMapper.selectCount(wrapper);
    }
}
