package com.danmaku.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.danmaku.user.entity.Announcement;

import java.util.List;
import java.util.Map;

public interface AnnouncementService {

    List<Announcement> getActiveAnnouncements();

    Page<Announcement> getAnnouncementList(Integer page, Integer size);

    Announcement createAnnouncement(Announcement announcement);

    Announcement updateAnnouncement(Announcement announcement);

    void deleteAnnouncement(Long id);

    void sendNotification(Long userId, Integer type, String title, String content, Long relatedId);

    Map<String, Object> getNotifications(Long userId, Integer page, Integer size, Integer type, Integer excludeType);

    Long getUnreadCount(Long userId);

    void markAsRead(Long notificationId);

    void markAllAsRead(Long userId);
}
