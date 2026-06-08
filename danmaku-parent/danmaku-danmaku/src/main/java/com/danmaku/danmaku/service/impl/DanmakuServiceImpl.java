package com.danmaku.danmaku.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.danmaku.common.exception.BusinessException;
import com.danmaku.common.model.dto.DanmakuDTO;
import com.danmaku.common.model.dto.UserDTO;
import com.danmaku.common.model.request.SaveDanmakuRequest;
import com.danmaku.common.dubbo.service.UserDubboService;
import com.danmaku.common.dubbo.service.VideoDubboService;
import com.danmaku.danmaku.entity.Danmaku;
import com.danmaku.danmaku.mapper.DanmakuMapper;
import com.danmaku.danmaku.service.DanmakuService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class DanmakuServiceImpl implements DanmakuService {

    @Autowired
    private DanmakuMapper danmakuMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @DubboReference(version = "1.0.0", protocol = "dubbo", check = false, timeout = 3000)
    private UserDubboService userDubboService;

    @DubboReference(version = "1.0.0", protocol = "dubbo", check = false, timeout = 3000)
    private VideoDubboService videoDubboService;

    private static final String DANMAKU_CACHE_KEY = "danmaku:video:";
    private static final long CACHE_EXPIRE_MINUTES = 30;

    @Override
    public List<DanmakuDTO> getDanmakuByVideoId(Long videoId) {
        String cacheKey = DANMAKU_CACHE_KEY + videoId;

        @SuppressWarnings("unchecked")
        List<DanmakuDTO> cached = (List<DanmakuDTO>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        LambdaQueryWrapper<Danmaku> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Danmaku::getVideoId, videoId)
               .orderByAsc(Danmaku::getTimePoint);
        List<Danmaku> danmakuList = danmakuMapper.selectList(wrapper);

        List<DanmakuDTO> result = convertToDTOList(danmakuList);
        redisTemplate.opsForValue().set(cacheKey, result, CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);

        return result;
    }

    @Override
    public List<DanmakuDTO> getDanmakuByTimeRange(Long videoId, Float startTime, Float endTime) {
        LambdaQueryWrapper<Danmaku> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Danmaku::getVideoId, videoId)
               .between(Danmaku::getTimePoint, new BigDecimal(startTime.toString()), new BigDecimal(endTime.toString()))
               .orderByAsc(Danmaku::getTimePoint);
        List<Danmaku> danmakuList = danmakuMapper.selectList(wrapper);
        return convertToDTOList(danmakuList);
    }

    @Override
    public DanmakuDTO saveDanmaku(SaveDanmakuRequest request) {
        Danmaku danmaku = new Danmaku();
        danmaku.setVideoId(request.getVideoId());
        danmaku.setUserId(request.getUserId());
        danmaku.setContent(request.getContent());
        danmaku.setColor(request.getColor() != null ? request.getColor() : "#FFFFFF");
        danmaku.setPosition(request.getPosition() != null ? request.getPosition() : 1);
        danmaku.setTimePoint(new BigDecimal(request.getTimePoint().toString()));

        danmakuMapper.insert(danmaku);

        videoDubboService.incrementDanmakuCount(request.getVideoId());

        DanmakuDTO dto = new DanmakuDTO();
        BeanUtils.copyProperties(danmaku, dto);
        dto.setUsername("用户" + request.getUserId());

        String cacheKey = DANMAKU_CACHE_KEY + request.getVideoId();
        redisTemplate.delete(cacheKey);

        return dto;
    }

    @Override
    public boolean deleteDanmaku(Long danmakuId, Long userId) {
        return deleteDanmaku(danmakuId, userId, null);
    }

    @Override
    public boolean deleteDanmaku(Long danmakuId, Long userId, Integer role) {
        Danmaku danmaku = danmakuMapper.selectById(danmakuId);
        if (danmaku == null) {
            throw new BusinessException(404, "弹幕不存在");
        }
        boolean isAdmin = role != null && role == com.danmaku.common.constant.AuthConstants.ROLE_ADMIN;
        if (!isAdmin && !danmaku.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权限删除");
        }
        danmakuMapper.deleteById(danmakuId);

        videoDubboService.decrementDanmakuCount(danmaku.getVideoId());

        String cacheKey = DANMAKU_CACHE_KEY + danmaku.getVideoId();
        redisTemplate.delete(cacheKey);

        return true;
    }

    private List<DanmakuDTO> convertToDTOList(List<Danmaku> danmakuList) {
        List<DanmakuDTO> result = new ArrayList<>();
        for (Danmaku danmaku : danmakuList) {
            DanmakuDTO dto = new DanmakuDTO();
            BeanUtils.copyProperties(danmaku, dto);
            dto.setUsername("用户" + danmaku.getUserId());
            result.add(dto);
        }
        return result;
    }

    @Override
    public List<DanmakuDTO> getDanmakuByUserId(Long userId, Integer page, Integer size) {
        LambdaQueryWrapper<Danmaku> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Danmaku::getUserId, userId)
               .orderByDesc(Danmaku::getCreateTime);
        List<Danmaku> danmakuList = danmakuMapper.selectList(wrapper);
        int start = (page - 1) * size;
        int end = Math.min(start + size, danmakuList.size());
        if (start >= danmakuList.size()) {
            return new ArrayList<>();
        }
        return convertToDTOList(danmakuList.subList(start, end));
    }

    @Override
    public Page<DanmakuDTO> getDanmakuListForAdmin(Long videoId, String content, Integer page, Integer size) {
        Page<Danmaku> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<Danmaku> wrapper = new LambdaQueryWrapper<>();
        if (videoId != null) {
            wrapper.eq(Danmaku::getVideoId, videoId);
        }
        if (content != null && !content.trim().isEmpty()) {
            wrapper.like(Danmaku::getContent, content.trim());
        }
        wrapper.orderByDesc(Danmaku::getCreateTime);
        Page<Danmaku> danmakuPage = danmakuMapper.selectPage(pageInfo, wrapper);

        Page<DanmakuDTO> result = new Page<>(danmakuPage.getCurrent(), danmakuPage.getSize(), danmakuPage.getTotal());
        List<DanmakuDTO> dtoList = convertToDTOListWithUsername(danmakuPage.getRecords());
        result.setRecords(dtoList);
        return result;
    }

    private List<DanmakuDTO> convertToDTOListWithUsername(List<Danmaku> danmakuList) {
        if (danmakuList == null || danmakuList.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> userIds = danmakuList.stream()
                .map(Danmaku::getUserId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, String> usernameMap = userIds.stream()
                .collect(Collectors.toMap(
                        userId -> userId,
                        userId -> {
                            try {
                                UserDTO user = userDubboService.getUserById(userId);
                                return user != null ? user.getUsername() : "用户" + userId;
                            } catch (Exception e) {
                                return "用户" + userId;
                            }
                        }
                ));

        return danmakuList.stream().map(danmaku -> {
            DanmakuDTO dto = new DanmakuDTO();
            BeanUtils.copyProperties(danmaku, dto);
            dto.setUsername(usernameMap.getOrDefault(danmaku.getUserId(), "用户" + danmaku.getUserId()));
            return dto;
        }).collect(Collectors.toList());
    }
}
