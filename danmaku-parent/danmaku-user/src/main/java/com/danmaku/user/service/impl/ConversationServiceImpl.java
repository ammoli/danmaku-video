package com.danmaku.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.danmaku.user.entity.Conversation;
import com.danmaku.user.mapper.ConversationMapper;
import com.danmaku.user.service.ConversationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ConversationServiceImpl implements ConversationService {

    @Autowired
    private ConversationMapper conversationMapper;

    @Override
    @Transactional
    public void createOrUpdateConversation(Long userId1, Long userId2, String lastMessage) {
        Long smallerId = Math.min(userId1, userId2);
        Long largerId = Math.max(userId1, userId2);

        LambdaQueryWrapper<Conversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Conversation::getUserId1, smallerId)
               .eq(Conversation::getUserId2, largerId);
        Conversation conversation = conversationMapper.selectOne(wrapper);

        if (conversation == null) {
            conversation = new Conversation();
            conversation.setUserId1(smallerId);
            conversation.setUserId2(largerId);
            conversation.setLastMessage(lastMessage);
            conversation.setLastTime(LocalDateTime.now());
            conversation.setCreateTime(LocalDateTime.now());
            conversationMapper.insert(conversation);
        } else {
            conversation.setLastMessage(lastMessage);
            conversation.setLastTime(LocalDateTime.now());
            conversationMapper.updateById(conversation);
        }
    }

    @Override
    public Conversation getConversationByUsers(Long userId1, Long userId2) {
        Long smallerId = Math.min(userId1, userId2);
        Long largerId = Math.max(userId1, userId2);

        LambdaQueryWrapper<Conversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Conversation::getUserId1, smallerId)
               .eq(Conversation::getUserId2, largerId);
        return conversationMapper.selectOne(wrapper);
    }

    @Override
    public List<Conversation> getUserConversations(Long userId) {
        LambdaQueryWrapper<Conversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Conversation::getUserId1, userId)
               .or()
               .eq(Conversation::getUserId2, userId);
        wrapper.orderByDesc(Conversation::getLastTime);
        return conversationMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public void deleteConversation(Long userId1, Long userId2) {
        Long smallerId = Math.min(userId1, userId2);
        Long largerId = Math.max(userId1, userId2);

        LambdaQueryWrapper<Conversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Conversation::getUserId1, smallerId)
               .eq(Conversation::getUserId2, largerId);
        conversationMapper.delete(wrapper);
    }
}
