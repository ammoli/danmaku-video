package com.danmaku.video.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.danmaku.common.dubbo.service.UserDubboService;
import com.danmaku.common.exception.BusinessException;
import com.danmaku.common.model.dto.UserDTO;
import com.danmaku.common.model.dto.VideoDTO;
import com.danmaku.video.entity.Category;
import com.danmaku.video.entity.Video;
import com.danmaku.video.entity.WatchHistory;
import com.danmaku.video.mapper.CategoryMapper;
import com.danmaku.video.mapper.VideoMapper;
import com.danmaku.video.mapper.WatchHistoryMapper;
import com.danmaku.video.service.WatchHistoryService;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class WatchHistoryServiceImpl implements WatchHistoryService {

    @Autowired
    private WatchHistoryMapper watchHistoryMapper;

    @Autowired
    private VideoMapper videoMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @DubboReference(version = "1.0.0", protocol = "dubbo")
    private UserDubboService userDubboService;

    @Override
    public void recordWatchHistory(Long userId, Long videoId) {
        Video video = videoMapper.selectById(videoId);
        if (video == null) {
            throw new BusinessException(404, "视频不存在");
        }

        LambdaQueryWrapper<WatchHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WatchHistory::getUserId, userId).eq(WatchHistory::getVideoId, videoId);
        WatchHistory existing = watchHistoryMapper.selectOne(wrapper);

        if (existing != null) {
            existing.setUpdateTime(LocalDateTime.now());
            watchHistoryMapper.updateById(existing);
        } else {
            WatchHistory history = new WatchHistory();
            history.setUserId(userId);
            history.setVideoId(videoId);
            history.setCreateTime(LocalDateTime.now());
            history.setUpdateTime(LocalDateTime.now());
            watchHistoryMapper.insert(history);
        }
    }

    @Override
    public List<VideoDTO> getWatchHistory(Long userId, Integer page, Integer size) {
        Page<WatchHistory> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<WatchHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WatchHistory::getUserId, userId);
        wrapper.orderByDesc(WatchHistory::getUpdateTime);
        Page<WatchHistory> result = watchHistoryMapper.selectPage(pageInfo, wrapper);

        List<VideoDTO> videoDTOs = new ArrayList<>();
        for (WatchHistory history : result.getRecords()) {
            Video video = videoMapper.selectById(history.getVideoId());
            if (video != null && video.getStatus() != null && video.getStatus() == 1) {
                VideoDTO dto = new VideoDTO();
                BeanUtils.copyProperties(video, dto);
                dto.setWatchTime(history.getUpdateTime());

                if (video.getCategoryId() != null) {
                    Category category = categoryMapper.selectById(video.getCategoryId());
                    if (category != null) {
                        dto.setCategoryName(category.getName());
                    }
                }

                if (video.getUserId() != null) {
                    try {
                        UserDTO userDTO = userDubboService.getUserById(video.getUserId());
                        if (userDTO != null) {
                            dto.setUsername(userDTO.getUsername());
                            dto.setNickname(userDTO.getNickname());
                            dto.setAvatar(userDTO.getAvatar());
                        }
                    } catch (Exception e) {
                        log.warn("获取用户信息失败, userId: {}", video.getUserId());
                    }
                }

                videoDTOs.add(dto);
            }
        }
        return videoDTOs;
    }

    @Override
    public void clearWatchHistory(Long userId) {
        LambdaQueryWrapper<WatchHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WatchHistory::getUserId, userId);
        watchHistoryMapper.delete(wrapper);
    }

    @Override
    public void deleteWatchHistory(Long userId, Long videoId) {
        LambdaQueryWrapper<WatchHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WatchHistory::getUserId, userId).eq(WatchHistory::getVideoId, videoId);
        watchHistoryMapper.delete(wrapper);
    }
}
