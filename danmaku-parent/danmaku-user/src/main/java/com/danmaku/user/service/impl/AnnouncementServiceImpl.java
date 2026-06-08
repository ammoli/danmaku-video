package com.danmaku.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.danmaku.user.entity.Announcement;
import com.danmaku.user.mapper.AnnouncementMapper;
import com.danmaku.user.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    @Autowired
    private AnnouncementMapper announcementMapper;

    @Override
    public List<Announcement> getActiveAnnouncements() {
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getStatus, 1)
               .orderByDesc(Announcement::getCreateTime);
        return announcementMapper.selectList(wrapper);
    }

    @Override
    public Page<Announcement> getAnnouncementList(Integer page, Integer size) {
        Page<Announcement> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Announcement::getCreateTime);
        return announcementMapper.selectPage(pageInfo, wrapper);
    }

    @Override
    public Announcement createAnnouncement(Announcement announcement) {
        announcement.setCreateTime(LocalDateTime.now());
        announcement.setUpdateTime(LocalDateTime.now());
        if (announcement.getStatus() == null) {
            announcement.setStatus(1);
        }
        if (announcement.getType() == null) {
            announcement.setType(1);
        }
        announcementMapper.insert(announcement);
        return announcement;
    }

    @Override
    public Announcement updateAnnouncement(Announcement announcement) {
        announcement.setUpdateTime(LocalDateTime.now());
        announcementMapper.updateById(announcement);
        return announcement;
    }

    @Override
    public void deleteAnnouncement(Long id) {
        announcementMapper.deleteById(id);
    }

    @Override
    public void sendNotification(Long userId, Integer type, String title, String content, Long relatedId) {
        Announcement announcement = new Announcement();
        announcement.setUserId(userId);
        announcement.setType(type);
        announcement.setTitle(title);
        announcement.setContent(content);
        announcement.setRelatedId(relatedId);
        announcement.setIsRead(0);
        announcement.setCreateTime(LocalDateTime.now());
        announcementMapper.insert(announcement);
    }

    @Override
    public Map<String, Object> getNotifications(Long userId, Integer page, Integer size, Integer type, Integer excludeType) {
        Page<Announcement> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getUserId, userId);
        if (type != null) {
            wrapper.eq(Announcement::getType, type);
        }
        if (excludeType != null) {
            wrapper.ne(Announcement::getType, excludeType);
        }
        wrapper.orderByDesc(Announcement::getCreateTime);
        Page<Announcement> result = announcementMapper.selectPage(pageInfo, wrapper);
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("page", result.getCurrent());
        data.put("size", result.getSize());
        return data;
    }

    @Override
    public Long getUnreadCount(Long userId) {
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getUserId, userId)
               .eq(Announcement::getIsRead, 0);
        return announcementMapper.selectCount(wrapper);
    }

    @Override
    public void markAsRead(Long notificationId) {
        Announcement announcement = announcementMapper.selectById(notificationId);
        if (announcement != null) {
            announcement.setIsRead(1);
            announcementMapper.updateById(announcement);
        }
    }

    @Override
    public void markAllAsRead(Long userId) {
        LambdaUpdateWrapper<Announcement> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Announcement::getUserId, userId)
               .eq(Announcement::getIsRead, 0)
               .set(Announcement::getIsRead, 1);
        announcementMapper.update(null, wrapper);
    }
}
