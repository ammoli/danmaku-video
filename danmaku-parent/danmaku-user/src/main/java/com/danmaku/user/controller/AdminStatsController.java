package com.danmaku.user.controller;

import com.danmaku.common.util.RespResult;
import com.danmaku.common.dubbo.service.DanmakuDubboService;
import com.danmaku.common.dubbo.service.VideoDubboService;
import com.danmaku.user.mapper.UserMapper;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/stats")
public class AdminStatsController {

    @Autowired
    private UserMapper userMapper;

    @DubboReference(version = "1.0.0", check = false)
    private VideoDubboService videoDubboService;

    @DubboReference(version = "1.0.0", check = false)
    private DanmakuDubboService danmakuDubboService;

    @GetMapping("/summary")
    public RespResult<Map<String, Object>> getSummary() {
        Map<String, Object> stats = new HashMap<>();

        Long totalUsers = userMapper.selectCount(null);
        Long todayUsers = userMapper.selectTodayCount();
        Long totalVideos = 0L;
        Long todayVideos = 0L;
        Long totalDanmaku = 0L;
        Long todayDanmaku = 0L;
        Long totalViews = 0L;

        try {
            totalVideos = videoDubboService.getVideoCount();
            todayVideos = videoDubboService.getTodayVideoCount();
            totalViews = videoDubboService.getTotalViewCount();
        } catch (Exception e) {
        }

        try {
            totalDanmaku = danmakuDubboService.getDanmakuCount();
            todayDanmaku = danmakuDubboService.getTodayDanmakuCount();
        } catch (Exception e) {
        }

        stats.put("totalUsers", totalUsers);
        stats.put("totalVideos", totalVideos);
        stats.put("totalDanmaku", totalDanmaku);
        stats.put("totalViews", totalViews);
        stats.put("todayUsers", todayUsers);
        stats.put("todayVideos", todayVideos);
        stats.put("todayDanmaku", todayDanmaku);

        return RespResult.success(stats);
    }

    @GetMapping("/danmaku-trend")
    public RespResult<List<Map<String, Object>>> getDanmakuTrend(@RequestParam(required = false, defaultValue = "7d") String period) {
        try {
            List<Map<String, Object>> trend = danmakuDubboService.getDanmakuTrend(period);
            return RespResult.success(trend);
        } catch (Exception e) {
            return RespResult.success(List.of());
        }
    }

    @GetMapping("/user-activity")
    public RespResult<List<Map<String, Object>>> getUserActivity() {
        try {
            List<Map<String, Object>> activity = userMapper.selectHourlyActivity();
            return RespResult.success(activity);
        } catch (Exception e) {
            return RespResult.success(List.of());
        }
    }

    @GetMapping("/top-videos")
    public RespResult<List<Map<String, Object>>> getTopVideos(@RequestParam(required = false, defaultValue = "10") Integer limit) {
        try {
            List<Map<String, Object>> videos = videoDubboService.getTopVideos(limit);
            return RespResult.success(videos);
        } catch (Exception e) {
            return RespResult.success(List.of());
        }
    }

    @GetMapping("/counts")
    public RespResult<Map<String, Object>> getCounts() {
        Map<String, Object> counts = new HashMap<>();

        Long totalVideos = 0L;
        Long totalDanmaku = 0L;

        try {
            totalVideos = videoDubboService.getVideoCount();
        } catch (Exception e) {
        }

        try {
            totalDanmaku = danmakuDubboService.getDanmakuCount();
        } catch (Exception e) {
        }

        counts.put("totalVideos", totalVideos);
        counts.put("totalDanmaku", totalDanmaku);

        return RespResult.success(counts);
    }
}
