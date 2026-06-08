package com.danmaku.video.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.danmaku.common.util.RespResult;
import com.danmaku.video.entity.Comment;
import com.danmaku.video.entity.Video;
import com.danmaku.video.entity.VideoFavorite;
import com.danmaku.video.mapper.CommentMapper;
import com.danmaku.video.mapper.VideoFavoriteMapper;
import com.danmaku.video.mapper.VideoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/creator/stats")
public class CreatorStatsController {

    @Autowired
    private VideoMapper videoMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private VideoFavoriteMapper videoFavoriteMapper;

    @GetMapping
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
}
