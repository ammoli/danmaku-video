package com.danmaku.video.service;

import com.danmaku.video.entity.CommentLike;

import java.util.List;

/**
 * 评论点赞服务接口
 * 提供评论点赞相关的业务逻辑
 */
public interface CommentLikeService {

    /**
     * 点赞评论
     *
     * @param userId    用户ID
     * @param commentId 评论ID
     */
    void likeComment(Long userId, Long commentId);

    /**
     * 取消点赞评论
     *
     * @param userId    用户ID
     * @param commentId 评论ID
     */
    void unlikeComment(Long userId, Long commentId);

    /**
     * 检查用户是否已点赞该评论
     *
     * @param userId    用户ID
     * @param commentId 评论ID
     * @return 如果已点赞返回true，否则返回false
     */
    boolean hasLiked(Long userId, Long commentId);

    /**
     * 获取评论的点赞列表
     *
     * @param commentId 评论ID
     * @return 点赞记录列表
     */
    List<CommentLike> getCommentLikes(Long commentId);

    /**
     * 获取评论的点赞数
     *
     * @param commentId 评论ID
     * @return 点赞数量
     */
    int getCommentLikeCount(Long commentId);
}
