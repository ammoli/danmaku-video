package com.danmaku.video.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.danmaku.common.constant.AuthConstants;
import com.danmaku.common.exception.BusinessException;
import com.danmaku.common.util.RespResult;
import com.danmaku.video.entity.Video;
import com.danmaku.video.mapper.VideoMapper;
import com.danmaku.video.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/video")
public class AdminVideoController {

    @Autowired
    private VideoService videoService;

    @Autowired
    private VideoMapper videoMapper;

    @GetMapping("/list")
    public RespResult<Page<Video>> getVideoList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestHeader("X-Role") Integer role) {
        checkAdminRole(role);
        Page<Video> pageInfo = new Page<>(page, size);
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Video>();
        if (status != null) {
            wrapper.eq(Video::getStatus, status);
        }
        if (categoryId != null) {
            wrapper.eq(Video::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            String trimmed = keyword.trim();
            if (trimmed.matches("\\d+")) {
                wrapper.eq(Video::getId, Long.valueOf(trimmed));
            } else {
                wrapper.like(Video::getTitle, trimmed);
            }
        }
        wrapper.orderByDesc(Video::getCreateTime);
        Page<Video> result = videoMapper.selectPage(pageInfo, wrapper);
        return RespResult.success(result);
    }

    @GetMapping("/{id}")
    public RespResult<Video> getVideoById(
            @PathVariable Long id,
            @RequestHeader("X-Role") Integer role) {
        checkAdminRole(role);
        Video video = videoService.getVideoById(id);
        if (video == null) {
            throw new BusinessException(404, "视频不存在");
        }
        return RespResult.success(video);
    }

    @PutMapping("/{id}/status")
    public RespResult<Void> updateVideoStatus(
            @PathVariable Long id,
            @RequestParam Integer status,
            @RequestHeader("X-Role") Integer role) {
        checkAdminRole(role);
        if (status < 0 || status > 3) {
            throw new BusinessException(400, "无效的状态值");
        }
        Video video = videoMapper.selectById(id);
        if (video == null) {
            throw new BusinessException(404, "视频不存在");
        }
        if (status == 1 && video.getStatus() == 3) {
            if (video.getPendingTitle() != null) {
                video.setTitle(video.getPendingTitle());
            }
            if (video.getPendingDescription() != null) {
                video.setDescription(video.getPendingDescription());
            }
            if (video.getPendingCoverUrl() != null) {
                video.setCoverUrl(video.getPendingCoverUrl());
            }
            if (video.getPendingCategoryId() != null) {
                video.setCategoryId(video.getPendingCategoryId());
            }
            if (video.getPendingTags() != null) {
                video.setTags(video.getPendingTags());
            }
            video.setPendingTitle(null);
            video.setPendingDescription(null);
            video.setPendingCoverUrl(null);
            video.setPendingCategoryId(null);
            video.setPendingTags(null);
        } else if (status == 2 && video.getStatus() == 3) {
            video.setPendingTitle(null);
            video.setPendingDescription(null);
            video.setPendingCoverUrl(null);
            video.setPendingCategoryId(null);
            video.setPendingTags(null);
            video.setStatus(1);
        } else {
            video.setStatus(status);
        }
        videoMapper.updateById(video);
        return RespResult.success();
    }

    @DeleteMapping("/{id}")
    public RespResult<Void> deleteVideo(
            @PathVariable Long id,
            @RequestHeader("X-Role") Integer role) {
        checkAdminRole(role);
        Video video = videoMapper.selectById(id);
        if (video == null) {
            throw new BusinessException(404, "视频不存在");
        }
        videoService.deleteVideo(id);
        return RespResult.success();
    }

    private void checkAdminRole(Integer role) {
        if (role == null || role != AuthConstants.ROLE_ADMIN) {
            throw new BusinessException(403, "无权限访问");
        }
    }
}