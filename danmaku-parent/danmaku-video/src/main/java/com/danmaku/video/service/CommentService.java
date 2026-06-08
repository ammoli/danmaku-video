package com.danmaku.video.service;

import com.danmaku.video.entity.Comment;

import java.util.List;
import java.util.Map;

public interface CommentService {

    /**
     * 获取视频评论列表
     */
    List<Map<String, Object>> getCommentsByVideoId(Long videoId, Integer page, Integer size);

    /**
     * 发表评论
     */
    Comment addComment(Long videoId, Long userId, String content);

    /**
     * 回复评论
     */
    Comment replyComment(Long commentId, Long userId, String content);

    /**
     * 删除评论
     */
    void deleteComment(Long commentId, Long userId);

    /**
     * 点赞评论
     */
    void likeComment(Long commentId, Long userId);

    /**
     * 取消点赞评论
     */
    void unlikeComment(Long commentId, Long userId);

    /**
     * 检查用户是否点赞了评论
     */
    boolean isCommentLiked(Long commentId, Long userId);

    /**
     * 获取创作者视频的评论列表
     */
    List<Map<String, Object>> getMyComments(Long userId, Integer page, Integer size);
}
