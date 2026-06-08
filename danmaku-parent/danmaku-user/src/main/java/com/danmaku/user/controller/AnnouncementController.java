package com.danmaku.user.controller;

import com.danmaku.common.util.RespResult;
import com.danmaku.user.entity.Announcement;
import com.danmaku.user.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @GetMapping("/active")
    public RespResult<List<Announcement>> getActiveAnnouncements() {
        return RespResult.success(announcementService.getActiveAnnouncements());
    }

    @GetMapping("/list")
    public RespResult<Map<String, Object>> getNotifications(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer excludeType,
            @RequestHeader("X-User-Id") Long userId) {
        return RespResult.success(announcementService.getNotifications(userId, page, size, type, excludeType));
    }

    @GetMapping("/unread-count")
    public RespResult<Map<String, Long>> getUnreadCount(@RequestHeader("X-User-Id") Long userId) {
        Map<String, Long> result = new HashMap<>();
        result.put("count", announcementService.getUnreadCount(userId));
        return RespResult.success(result);
    }

    @PutMapping("/{id}/read")
    public RespResult<Void> markAsRead(@PathVariable Long id) {
        announcementService.markAsRead(id);
        return RespResult.success();
    }

    @PutMapping("/read-all")
    public RespResult<Void> markAllAsRead(@RequestHeader("X-User-Id") Long userId) {
        announcementService.markAllAsRead(userId);
        return RespResult.success();
    }
}
