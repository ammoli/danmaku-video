package com.danmaku.user.controller;

import com.danmaku.common.dubbo.service.VideoDubboService;
import com.danmaku.common.model.dto.VideoDTO;
import com.danmaku.common.model.request.CreatorApplicationRequest;
import com.danmaku.common.util.RespResult;
import com.danmaku.user.service.CreatorApplicationService;
import com.danmaku.user.service.UserFollowService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/creator")
public class CreatorController {

    @Autowired
    private CreatorApplicationService creatorApplicationService;

    @Autowired
    private UserFollowService userFollowService;

    @DubboReference(version = "1.0.0", check = false)
    private VideoDubboService videoDubboService;

    @PostMapping("/apply")
    public RespResult<Void> applyCreator(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody CreatorApplicationRequest request) {
        creatorApplicationService.applyCreator(userId, request.getRealName(), request.getIdCard());
        return RespResult.success();
    }

    @GetMapping("/data/overview")
    public RespResult<Map<String, Object>> getDataOverview(@RequestHeader("X-User-Id") Long userId) {
        Map<String, Object> data = new HashMap<>();
        Map<String, Object> overview = new HashMap<>();

        List<VideoDTO> videos = videoDubboService.getVideosByUserId(userId);

        long totalViews = 0L;
        long totalLikes = 0L;
        long totalDanmus = 0L;
        for (VideoDTO v : videos) {
            totalViews += v.getViewCount() != null ? v.getViewCount() : 0;
            totalLikes += v.getLikeCount() != null ? v.getLikeCount() : 0;
            totalDanmus += v.getDanmakuCount() != null ? v.getDanmakuCount() : 0;
        }

        long totalComments = videoDubboService.getCommentCountByUserId(userId);
        long totalFavorites = videoDubboService.getFavoriteCountByUserId(userId);
        long totalFans = userFollowService.getFollowerCount(userId);

        overview.put("totalViews", totalViews);
        overview.put("totalLikes", totalLikes);
        overview.put("totalComments", totalComments);
        overview.put("totalDanmus", totalDanmus);
        overview.put("totalFans", totalFans);
        overview.put("totalCoins", totalFavorites);
        overview.put("viewTrend", 0);
        overview.put("likeTrend", 0);
        overview.put("commentTrend", 0);
        overview.put("danmuTrend", 0);
        overview.put("fansTrend", 0);
        overview.put("coinTrend", 0);
        data.put("overview", overview);

        data.put("viewChart", Collections.emptyList());
        data.put("fansChart", Collections.emptyList());

        List<Map<String, Object>> topWorks = videos.stream()
                .sorted((a, b) -> Long.compare(
                        b.getViewCount() != null ? b.getViewCount() : 0,
                        a.getViewCount() != null ? a.getViewCount() : 0))
                .limit(5)
                .map(v -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("id", v.getId());
                    item.put("title", v.getTitle());
                    item.put("viewCount", v.getViewCount());
                    item.put("likeCount", v.getLikeCount());
                    item.put("commentCount", 0);
                    item.put("coverUrl", v.getCoverUrl() != null ? v.getCoverUrl() : "");
                    return item;
                })
                .collect(Collectors.toList());
        data.put("topWorks", topWorks);

        return RespResult.success(data);
    }

    @GetMapping("/data/works")
    public RespResult<Map<String, Object>> getWorksAnalysis(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "7") Integer days) {
        Map<String, Object> data = new HashMap<>();

        List<VideoDTO> videos = videoDubboService.getVideosByUserId(userId);

        long totalViews = 0L;
        long totalLikes = 0L;
        long totalDanmus = 0L;
        for (VideoDTO v : videos) {
            totalViews += v.getViewCount() != null ? v.getViewCount() : 0;
            totalLikes += v.getLikeCount() != null ? v.getLikeCount() : 0;
            totalDanmus += v.getDanmakuCount() != null ? v.getDanmakuCount() : 0;
        }
        long totalComments = videoDubboService.getCommentCountByUserId(userId);
        long totalFavorites = videoDubboService.getFavoriteCountByUserId(userId);

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalWorks", videos.size());
        summary.put("totalViews", totalViews);
        summary.put("avgViews", videos.isEmpty() ? 0 : totalViews / videos.size());
        summary.put("totalInteractions", totalLikes + totalComments + totalDanmus + totalFavorites);
        data.put("summary", summary);

        data.put("trendChart", Collections.emptyList());

        Map<String, Integer> distMap = new LinkedHashMap<>();
        distMap.put("0-1万", 0);
        distMap.put("1-5万", 0);
        distMap.put("5-10万", 0);
        distMap.put("10-50万", 0);
        distMap.put("50万+", 0);
        for (VideoDTO v : videos) {
            long vc = v.getViewCount() != null ? v.getViewCount() : 0;
            if (vc < 10000) distMap.merge("0-1万", 1, Integer::sum);
            else if (vc < 50000) distMap.merge("1-5万", 1, Integer::sum);
            else if (vc < 100000) distMap.merge("5-10万", 1, Integer::sum);
            else if (vc < 500000) distMap.merge("10-50万", 1, Integer::sum);
            else distMap.merge("50万+", 1, Integer::sum);
        }
        data.put("distributionChart", distMap.entrySet().stream()
                .map(e -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("range", e.getKey());
                    item.put("count", e.getValue());
                    return item;
                }).collect(Collectors.toList()));

        data.put("pieChart", List.of(
                createPieItem("点赞", (int) totalLikes),
                createPieItem("投币/收藏", (int) totalFavorites),
                createPieItem("评论", (int) totalComments),
                createPieItem("弹幕", (int) totalDanmus)
        ));

        List<Map<String, Object>> worksList = videos.stream()
                .sorted((a, b) -> Long.compare(
                        b.getViewCount() != null ? b.getViewCount() : 0,
                        a.getViewCount() != null ? a.getViewCount() : 0))
                .map(v -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("id", v.getId());
                    item.put("title", v.getTitle());
                    item.put("viewCount", v.getViewCount());
                    item.put("likeCount", v.getLikeCount());
                    item.put("coinCount", 0);
                    item.put("commentCount", 0);
                    item.put("danmuCount", v.getDanmakuCount());
                    item.put("coverUrl", v.getCoverUrl() != null ? v.getCoverUrl() : "");
                    return item;
                })
                .collect(Collectors.toList());
        data.put("worksList", worksList);

        return RespResult.success(data);
    }

    @GetMapping("/data/fans")
    public RespResult<Map<String, Object>> getFansAnalysis(@RequestHeader("X-User-Id") Long userId) {
        Map<String, Object> data = new HashMap<>();
        Map<String, Object> stats = new HashMap<>();

        long totalFans = userFollowService.getFollowerCount(userId);

        stats.put("totalFans", totalFans);
        stats.put("newFans", 0);
        stats.put("lostFans", 0);
        stats.put("netGrowth", 0);
        stats.put("fansTrend", 0);
        data.put("stats", stats);

        data.put("fansTrendChart", Collections.emptyList());
        data.put("ageChart", Collections.emptyList());
        data.put("genderChart", Collections.emptyList());
        data.put("activeTimeChart", Collections.emptyList());
        data.put("interestChart", Collections.emptyList());
        data.put("recentFans", new ArrayList<>());

        return RespResult.success(data);
    }

    private Map<String, Object> createPieItem(String name, Integer value) {
        Map<String, Object> item = new HashMap<>();
        item.put("name", name);
        item.put("value", value);
        return item;
    }
}
