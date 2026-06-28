package com.danmaku.video.controller;

import com.danmaku.common.model.dto.VideoDTO;
import com.danmaku.common.util.RespResult;
import com.danmaku.video.service.WatchHistoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/video")
public class WatchHistoryController {

    @Autowired
    private WatchHistoryService watchHistoryService;

    @PostMapping("/{videoId}/history")
    public RespResult<Void> recordWatchHistory(@PathVariable Long videoId,
                                                @RequestHeader("X-User-Id") Long userId) {
        watchHistoryService.recordWatchHistory(userId, videoId);
        return RespResult.success();
    }

    @GetMapping("/my/history")
    public RespResult<List<VideoDTO>> getWatchHistory(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "12") Integer size,
            @RequestHeader("X-User-Id") Long userId) {
        return RespResult.success(watchHistoryService.getWatchHistory(userId, page, size));
    }

    @DeleteMapping("/my/history")
    public RespResult<Void> clearWatchHistory(@RequestHeader("X-User-Id") Long userId) {
        watchHistoryService.clearWatchHistory(userId);
        return RespResult.success();
    }

    @DeleteMapping("/{videoId}/history")
    public RespResult<Void> deleteWatchHistory(@PathVariable Long videoId,
                                                @RequestHeader("X-User-Id") Long userId) {
        watchHistoryService.deleteWatchHistory(userId, videoId);
        return RespResult.success();
    }
}
