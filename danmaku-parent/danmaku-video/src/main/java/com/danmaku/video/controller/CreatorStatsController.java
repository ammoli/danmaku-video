package com.danmaku.video.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.danmaku.common.dubbo.service.UserDubboService;
import com.danmaku.common.util.RespResult;
import com.danmaku.video.entity.Comment;
import com.danmaku.video.entity.Video;
import com.danmaku.video.entity.VideoFavorite;
import com.danmaku.video.entity.VideoLike;
import com.danmaku.video.mapper.CommentMapper;
import com.danmaku.video.mapper.VideoFavoriteMapper;
import com.danmaku.video.mapper.VideoLikeMapper;
import com.danmaku.video.mapper.VideoMapper;
import org.apache.dubbo.config.annotation.DubboReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/creator")
public class CreatorStatsController {

    private static final Logger log = LoggerFactory.getLogger(CreatorStatsController.class);

    @Autowired
    private VideoMapper videoMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private VideoFavoriteMapper videoFavoriteMapper;

    @Autowired
    private VideoLikeMapper videoLikeMapper;

    @DubboReference(version = "1.0.0")
    private UserDubboService userDubboService;

    /**
     * 创作者综合统计（兼容旧路径 /api/creator/stats）
     */
    @GetMapping("/stats")
    public RespResult<Map<String, Object>> getCreatorStats(@RequestHeader("X-User-Id") Long userId) {
        Map<String, Object> stats = new HashMap<>();

        LambdaQueryWrapper<Video> videoWrapper = new LambdaQueryWrapper<>();
        videoWrapper.eq(Video::getUserId, userId);
        List<Video> myVideos = videoMapper.selectList(videoWrapper);

        long totalViews = 0L;
        long totalLikes = 0L;
        long totalDanmaku = 0L;
        for (Video video : myVideos) {
            totalViews += video.getViewCount() != null ? video.getViewCount() : 0;
            totalLikes += video.getLikeCount() != null ? video.getLikeCount() : 0;
            totalDanmaku += video.getDanmakuCount() != null ? video.getDanmakuCount() : 0;
        }

        long totalComments = 0L;
        long totalFavorites = 0L;
        for (Video video : myVideos) {
            LambdaQueryWrapper<Comment> commentWrapper = new LambdaQueryWrapper<>();
            commentWrapper.eq(Comment::getVideoId, video.getId()).eq(Comment::getStatus, 1);
            totalComments += commentMapper.selectCount(commentWrapper);

            LambdaQueryWrapper<VideoFavorite> favWrapper = new LambdaQueryWrapper<>();
            favWrapper.eq(VideoFavorite::getVideoId, video.getId());
            totalFavorites += videoFavoriteMapper.selectCount(favWrapper);
        }

        stats.put("totalViews", totalViews);
        stats.put("totalLikes", totalLikes);
        stats.put("totalFavorites", totalFavorites);
        stats.put("totalComments", totalComments);
        stats.put("totalDanmaku", totalDanmaku);
        stats.put("totalVideos", myVideos.size());
        return RespResult.success(stats);
    }

    /**
     * 创作者数据中心 overview（供 Home.vue 顶部 6 项卡片使用）
     * 路径：/api/creator/data/overview
     */
    @GetMapping("/data/overview")
    public RespResult<Map<String, Object>> getDataOverview(@RequestHeader("X-User-Id") Long userId) {
        Map<String, Object> data = new HashMap<>();

        // 1. 该创作者所有视频
        LambdaQueryWrapper<Video> videoWrapper = new LambdaQueryWrapper<>();
        videoWrapper.eq(Video::getUserId, userId);
        List<Video> myVideos = videoMapper.selectList(videoWrapper);
        List<Long> myVideoIds = myVideos.stream().map(Video::getId).collect(Collectors.toList());

        // 2. 累计值（来自 video 实体）
        long totalViews = 0L, totalLikes = 0L, totalDanmaku = 0L, totalFavorites = 0L;
        for (Video v : myVideos) {
            totalViews += safe(v.getViewCount());
            totalLikes += safe(v.getLikeCount());
            totalDanmaku += safe(v.getDanmakuCount());
            totalFavorites += safe(v.getFavoriteCount());
        }

        // 3. 评论总数（来自 comment 表）
        long totalComments = 0L;
        if (!myVideoIds.isEmpty()) {
            LambdaQueryWrapper<Comment> cw = new LambdaQueryWrapper<>();
            cw.in(Comment::getVideoId, myVideoIds).eq(Comment::getStatus, 1);
            totalComments = commentMapper.selectCount(cw);
        }

        // 4. 关注/粉丝（通过 Dubbo 调 user 服务）
        long totalFans = 0L, totalFollows = 0L;
        try {
            Long fans = userDubboService.getFollowerCount(userId);
            Long follows = userDubboService.getFollowingCount(userId);
            totalFans = fans != null ? fans : 0L;
            totalFollows = follows != null ? follows : 0L;
        } catch (Exception e) {
            log.warn("调用 UserDubboService 获取粉丝/关注数失败，userId={}", userId, e);
        }

        // 5. trend 计算（近 7 天 vs 前 7 天）
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime last7Start = now.minusDays(7);
        LocalDateTime prev7Start = now.minusDays(14);

        double viewTrend = calcVideoCumTrend(myVideos, last7Start, prev7Start, Video::getViewCount);
        double likeTrend = calcVideoCumTrend(myVideos, last7Start, prev7Start, Video::getLikeCount);
        double danmuTrend = calcVideoCumTrend(myVideos, last7Start, prev7Start, Video::getDanmakuCount);

        double commentTrend = 0d, favTrend = 0d, videoLikeTrend = 0d;
        if (!myVideoIds.isEmpty()) {
            commentTrend = calcCommentTrend(myVideoIds, last7Start, prev7Start);
            favTrend = calcFavoriteTrend(myVideoIds, last7Start, prev7Start);
            videoLikeTrend = calcVideoLikeTrend(myVideoIds, last7Start, prev7Start);
        }

        // 6. 组装返回值（字段名对齐 Home.vue）
        Map<String, Object> overview = new HashMap<>();
        overview.put("totalViews", totalViews);
        overview.put("totalLikes", totalLikes);
        overview.put("totalFavorites", totalFavorites);
        overview.put("totalComments", totalComments);
        overview.put("totalDanmaku", totalDanmaku);
        overview.put("totalVideos", myVideos.size());
        overview.put("totalFans", totalFans);
        overview.put("totalFollows", totalFollows);
        overview.put("fansCount", totalFans);
        overview.put("followCount", totalFollows);
        overview.put("viewTrend", viewTrend);
        overview.put("likeTrend", likeTrend);
        overview.put("danmakuTrend", danmuTrend);
        overview.put("commentTrend", commentTrend);
        overview.put("favTrend", favTrend);
        overview.put("videoLikeTrend", videoLikeTrend);
        overview.put("fansTrend", 0d);
        overview.put("followTrend", 0d);
        data.put("overview", overview);
        return RespResult.success(data);
    }

    // ============ 辅助方法 ============

    private long safe(Long v) {
        return v != null ? v : 0L;
    }

    /**
     * 计算视频类累计字段的 trend：近 7 天发布的视频 vs 前 7 天发布的视频
     */
    private double calcVideoCumTrend(List<Video> videos, LocalDateTime last7Start, LocalDateTime prev7Start,
                                     Function<Video, Long> getter) {
        long current = 0L, previous = 0L;
        for (Video v : videos) {
            LocalDateTime t = v.getCreateTime();
            if (t == null) continue;
            long n = safe(getter.apply(v));
            if (!t.isBefore(last7Start)) {
                current += n;
            } else if (!t.isBefore(prev7Start)) {
                previous += n;
            }
        }
        return calcPercent(current, previous);
    }

    /**
     * 评论 trend（基于 comment 表的 create_time）
     */
    private double calcCommentTrend(List<Long> videoIds, LocalDateTime last7Start, LocalDateTime prev7Start) {
        long current = 0L, previous = 0L;
        for (Long vid : videoIds) {
            LambdaQueryWrapper<Comment> w1 = new LambdaQueryWrapper<>();
            w1.eq(Comment::getVideoId, vid).ge(Comment::getCreateTime, last7Start);
            current += commentMapper.selectCount(w1);

            LambdaQueryWrapper<Comment> w2 = new LambdaQueryWrapper<>();
            w2.eq(Comment::getVideoId, vid)
                    .ge(Comment::getCreateTime, prev7Start)
                    .lt(Comment::getCreateTime, last7Start);
            previous += commentMapper.selectCount(w2);
        }
        return calcPercent(current, previous);
    }

    /**
     * 收藏 trend（基于 user_video_favorite 表的 create_time）
     */
    private double calcFavoriteTrend(List<Long> videoIds, LocalDateTime last7Start, LocalDateTime prev7Start) {
        long current = 0L, previous = 0L;
        for (Long vid : videoIds) {
            LambdaQueryWrapper<VideoFavorite> w1 = new LambdaQueryWrapper<>();
            w1.eq(VideoFavorite::getVideoId, vid).ge(VideoFavorite::getCreateTime, last7Start);
            current += videoFavoriteMapper.selectCount(w1);

            LambdaQueryWrapper<VideoFavorite> w2 = new LambdaQueryWrapper<>();
            w2.eq(VideoFavorite::getVideoId, vid)
                    .ge(VideoFavorite::getCreateTime, prev7Start)
                    .lt(VideoFavorite::getCreateTime, last7Start);
            previous += videoFavoriteMapper.selectCount(w2);
        }
        return calcPercent(current, previous);
    }

    /**
     * 点赞 trend（基于 user_video_like 表的 create_time）
     */
    private double calcVideoLikeTrend(List<Long> videoIds, LocalDateTime last7Start, LocalDateTime prev7Start) {
        long current = 0L, previous = 0L;
        for (Long vid : videoIds) {
            LambdaQueryWrapper<VideoLike> w1 = new LambdaQueryWrapper<>();
            w1.eq(VideoLike::getVideoId, vid).ge(VideoLike::getCreateTime, last7Start);
            current += videoLikeMapper.selectCount(w1);

            LambdaQueryWrapper<VideoLike> w2 = new LambdaQueryWrapper<>();
            w2.eq(VideoLike::getVideoId, vid)
                    .ge(VideoLike::getCreateTime, prev7Start)
                    .lt(VideoLike::getCreateTime, last7Start);
            previous += videoLikeMapper.selectCount(w2);
        }
        return calcPercent(current, previous);
    }

    /**
     * 计算百分比变化：(current - previous) / previous * 100，保留 1 位小数
     * 前 7 天为 0 时：当前 > 0 返回 100，否则 0
     */
    private double calcPercent(long current, long previous) {
        if (previous == 0) {
            return current > 0 ? 100.0 : 0.0;
        }
        double change = ((double) (current - previous) / previous) * 100.0;
        return Math.round(change * 10.0) / 10.0;
    }
}
