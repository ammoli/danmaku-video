package com.danmaku.video.controller;

import com.danmaku.common.util.RespResult;
import com.danmaku.video.entity.Comment;
import com.danmaku.video.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 评论控制器
 * 提供评论相关的REST API接口
 */
@RestController
@RequestMapping("/api/comment")
public class CommentController {

    /**
     * 注入评论服务
     */
    @Autowired
    private CommentService commentService;

    /**
     * 获取视频评论列表
     *
     * @param videoId 视频ID
     * @param page    页码，默认1
     * @param size    每页数量，默认100
     * @return 评论列表
     */
    @GetMapping("/video/{videoId}")
    public RespResult<List<Map<String, Object>>> getCommentsByVideoId(
            @PathVariable Long videoId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "100") Integer size) {
        List<Map<String, Object>> comments = commentService.getCommentsByVideoId(videoId, page, size);
        return RespResult.success(comments);
    }

    /**
     * 发表评论
     *
     * @param params 请求参数，包含videoId和content
     * @param userId 用户ID，从请求头获取
     * @return 创建的评论对象
     */
    @PostMapping
    public RespResult<Comment> addComment(@RequestBody Map<String, Object> params,
                                      @RequestHeader("X-User-Id") Long userId) {
        Long videoId = Long.valueOf(params.get("videoId").toString());
        String content = params.get("content").toString();

        Comment comment = commentService.addComment(videoId, userId, content);
        return RespResult.success(comment);
    }

    /**
     * 回复评论
     *
     * @param commentId 被回复的评论ID
     * @param params    请求参数，包含content
     * @param userId    用户ID，从请求头获取
     * @return 创建的回复评论对象
     */
    @PostMapping("/{commentId}/reply")
    public RespResult<Comment> replyComment(@PathVariable Long commentId,
                                        @RequestBody Map<String, Object> params,
                                        @RequestHeader("X-User-Id") Long userId) {
        String content = params.get("content").toString();
        Comment reply = commentService.replyComment(commentId, userId, content);
        return RespResult.success(reply);
    }

    /**
     * 删除评论
     *
     * @param commentId 评论ID
     * @param userId    用户ID，从请求头获取
     * @return 操作结果
     */
    @DeleteMapping("/{commentId}")
    public RespResult<Void> deleteComment(@PathVariable Long commentId,
                                      @RequestHeader("X-User-Id") Long userId) {
        commentService.deleteComment(commentId, userId);
        return RespResult.success();
    }

    /**
     * 点赞评论
     *
     * @param commentId 评论ID
     * @param userId    用户ID，从请求头获取
     * @return 操作结果
     */
    @PostMapping("/{commentId}/like")
    public RespResult<Void> likeComment(@PathVariable Long commentId,
                                    @RequestHeader("X-User-Id") Long userId) {
        commentService.likeComment(commentId, userId);
        return RespResult.success();
    }

    /**
     * 取消点赞评论
     *
     * @param commentId 评论ID
     * @param userId    用户ID，从请求头获取
     * @return 操作结果
     */
    @DeleteMapping("/{commentId}/like")
    public RespResult<Void> unlikeComment(@PathVariable Long commentId,
                                      @RequestHeader("X-User-Id") Long userId) {
        commentService.unlikeComment(commentId, userId);
        return RespResult.success();
    }

    /**
     * 检查是否点赞
     *
     * @param commentId 评论ID
     * @param userId    用户ID，从请求头获取
     * @return 是否已点赞
     */
    @GetMapping("/{commentId}/liked")
    public RespResult<Boolean> isCommentLiked(@PathVariable Long commentId,
                                          @RequestHeader("X-User-Id") Long userId) {
        boolean liked = commentService.isCommentLiked(commentId, userId);
        return RespResult.success(liked);
    }

    /**
     * 获取创作者视频的评论列表
     *
     * @param page   页码，默认1
     * @param size   每页数量，默认10
     * @param userId 用户ID，从请求头获取
     * @return 评论列表
     */
    @GetMapping("/my")
    public RespResult<List<Map<String, Object>>> getMyComments(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestHeader("X-User-Id") Long userId) {
        List<Map<String, Object>> comments = commentService.getMyComments(userId, page, size);
        return RespResult.success(comments);
    }
}
