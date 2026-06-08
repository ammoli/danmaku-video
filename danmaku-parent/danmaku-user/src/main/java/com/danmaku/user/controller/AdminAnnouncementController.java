package com.danmaku.user.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.danmaku.common.util.RespResult;
import com.danmaku.user.entity.Announcement;
import com.danmaku.user.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/announcement")
public class AdminAnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @GetMapping("/list")
    public RespResult<Page<Announcement>> getAnnouncementList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return RespResult.success(announcementService.getAnnouncementList(page, size));
    }

    @PostMapping
    public RespResult<Announcement> createAnnouncement(@RequestBody Announcement announcement,
                                                        @RequestHeader("X-User-Id") Long userId) {
        announcement.setPublisherId(userId);
        return RespResult.success(announcementService.createAnnouncement(announcement));
    }

    @PutMapping("/{id}")
    public RespResult<Announcement> updateAnnouncement(@PathVariable Long id,
                                                        @RequestBody Announcement announcement) {
        announcement.setId(id);
        return RespResult.success(announcementService.updateAnnouncement(announcement));
    }

    @DeleteMapping("/{id}")
    public RespResult<Void> deleteAnnouncement(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return RespResult.success();
    }
}
