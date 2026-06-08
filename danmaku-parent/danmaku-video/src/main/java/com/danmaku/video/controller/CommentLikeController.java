package com.danmaku.video.controller;

import com.danmaku.common.util.RespResult;
import com.danmaku.video.service.CommentLikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/comment-like")
public class CommentLikeController {

    @Autowired
    private CommentLikeService commentLikeService;

    @PostMapping("/{commentId}")
    public RespResult<Void> likeComment(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long commentId) {
        commentLikeService.likeComment(userId, commentId);
        return RespResult.success();
    }

    @DeleteMapping("/{commentId}")
    public RespResult<Void> unlikeComment(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long commentId) {
        commentLikeService.unlikeComment(userId, commentId);
        return RespResult.success();
    }

    @GetMapping("/{commentId}/status")
    public RespResult<Map<String, Object>> getLikeStatus(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long commentId) {
        boolean hasLiked = commentLikeService.hasLiked(userId, commentId);
        int likeCount = commentLikeService.getCommentLikeCount(commentId);
        Map<String, Object> result = new HashMap<>();
        result.put("hasLiked", hasLiked);
        result.put("likeCount", likeCount);
        return RespResult.success(result);
    }

    @GetMapping("/{commentId}/count")
    public RespResult<Integer> getLikeCount(@PathVariable Long commentId) {
        int count = commentLikeService.getCommentLikeCount(commentId);
        return RespResult.success(count);
    }
}
