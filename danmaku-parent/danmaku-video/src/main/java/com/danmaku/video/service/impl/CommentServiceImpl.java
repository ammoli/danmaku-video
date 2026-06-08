package com.danmaku.video.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.danmaku.common.dubbo.service.UserDubboService;
import com.danmaku.common.exception.BusinessException;
import com.danmaku.common.model.dto.UserDTO;
import com.danmaku.video.entity.Comment;
import com.danmaku.video.entity.Video;
import com.danmaku.video.mapper.CommentMapper;
import com.danmaku.video.mapper.VideoMapper;
import com.danmaku.video.service.CommentService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 评论服务实现类
 * 提供评论的增删改查、点赞等业务逻辑
 */
@Service
public class CommentServiceImpl implements CommentService {

    /**
     * 注入评论Mapper
     */
    @Autowired
    private CommentMapper commentMapper;

    /**
     * 注入视频Mapper
     */
    @Autowired
    private VideoMapper videoMapper;

    /**
     * 注入用户Dubbo服务，用于跨服务调用用户信息
     */
    @DubboReference(version = "1.0.0", protocol = "dubbo", check = false)
    private UserDubboService userDubboService;

    /**
     * 注入Redis模板，用于存储点赞状态
     */
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * Redis中评论点赞的键前缀
     */
    private static final String COMMENT_LIKE_KEY = "comment:like:";

    /**
     * 根据视频ID获取评论列表（包含回复）
     *
     * @param videoId 视频ID
     * @param page    页码
     * @param size    每页数量
     * @return 评论列表，每个评论包含其回复
     */
    @Override
    public List<Map<String, Object>> getCommentsByVideoId(Long videoId, Integer page, Integer size) {
        // 查询一级评论
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getVideoId, videoId)
                .isNull(Comment::getParentId)
                .eq(Comment::getStatus, 1)
                .orderByDesc(Comment::getCreateTime);

        List<Comment> comments = commentMapper.selectList(wrapper);

        // 构建返回结果
        List<Map<String, Object>> result = new ArrayList<>();
        for (Comment comment : comments) {
            Map<String, Object> commentMap = buildCommentMap(comment);

            // 查询回复
            LambdaQueryWrapper<Comment> replyWrapper = new LambdaQueryWrapper<>();
            replyWrapper.eq(Comment::getParentId, comment.getId())
                    .eq(Comment::getStatus, 1)
                    .orderByAsc(Comment::getCreateTime);
            List<Comment> replies = commentMapper.selectList(replyWrapper);

            List<Map<String, Object>> replyList = replies.stream()
                    .map(this::buildCommentMap)
                    .collect(Collectors.toList());

            commentMap.put("replies", replyList);
            result.add(commentMap);
        }

        return result;
    }

    private Map<String, Object> buildCommentMap(Comment comment) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", comment.getId());
        map.put("videoId", comment.getVideoId());
        map.put("userId", comment.getUserId());

        String username = "用户" + comment.getUserId();
        String avatar = null;
        try {
            UserDTO userDTO = userDubboService.getUserById(comment.getUserId());
            if (userDTO != null && userDTO.getUsername() != null) {
                username = userDTO.getUsername();
                avatar = userDTO.getAvatar();
            }
        } catch (Exception e) {
        }
        map.put("username", username);
        map.put("avatar", avatar);

        map.put("content", comment.getContent());
        map.put("likeCount", comment.getLikeCount());
        map.put("createTime", comment.getCreateTime());
        map.put("parentId", comment.getParentId());
        map.put("replyToUserId", comment.getReplyToUserId());
        if (comment.getReplyToUserId() != null) {
            String replyToUsername = "用户" + comment.getReplyToUserId();
            try {
                UserDTO replyToUserDTO = userDubboService.getUserById(comment.getReplyToUserId());
                if (replyToUserDTO != null && replyToUserDTO.getUsername() != null) {
                    replyToUsername = replyToUserDTO.getUsername();
                }
            } catch (Exception e) {
            }
            map.put("replyToUsername", replyToUsername);
        }
        return map;
    }

    @Override
    public Comment addComment(Long videoId, Long userId, String content) {
        Comment comment = new Comment();
        comment.setVideoId(videoId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setLikeCount(0L);
        comment.setStatus(1);
        comment.setCreateTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());

        commentMapper.insert(comment);
        return comment;
    }

    @Override
    public Comment replyComment(Long commentId, Long userId, String content) {
        Comment parentComment = commentMapper.selectById(commentId);
        if (parentComment == null) {
            throw new BusinessException(404, "评论不存在");
        }

        Comment reply = new Comment();
        reply.setVideoId(parentComment.getVideoId());
        reply.setUserId(userId);
        reply.setParentId(commentId);
        reply.setReplyToUserId(parentComment.getUserId());
        reply.setContent(content);
        reply.setLikeCount(0L);
        reply.setStatus(1);
        reply.setCreateTime(LocalDateTime.now());
        reply.setUpdateTime(LocalDateTime.now());

        commentMapper.insert(reply);
        return reply;
    }

    @Override
    public void deleteComment(Long commentId, Long userId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException(404, "评论不存在");
        }

        if (!comment.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权限删除");
        }

        // 删除评论
        commentMapper.deleteById(commentId);

        // 删除该评论的所有回复
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getParentId, commentId);
        commentMapper.delete(wrapper);
    }

    @Override
    public void likeComment(Long commentId, Long userId) {
        String key = COMMENT_LIKE_KEY + commentId + ":" + userId;

        // 检查是否已点赞
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            return;
        }

        // 记录点赞
        redisTemplate.opsForValue().set(key, "1");

        // 增加点赞数
        Comment comment = commentMapper.selectById(commentId);
        if (comment != null) {
            comment.setLikeCount(comment.getLikeCount() + 1);
            commentMapper.updateById(comment);
        }
    }

    @Override
    public void unlikeComment(Long commentId, Long userId) {
        String key = COMMENT_LIKE_KEY + commentId + ":" + userId;

        // 检查是否已点赞
        if (Boolean.FALSE.equals(redisTemplate.hasKey(key))) {
            return;
        }

        // 删除点赞记录
        redisTemplate.delete(key);

        // 减少点赞数
        Comment comment = commentMapper.selectById(commentId);
        if (comment != null && comment.getLikeCount() > 0) {
            comment.setLikeCount(comment.getLikeCount() - 1);
            commentMapper.updateById(comment);
        }
    }

    @Override
    public boolean isCommentLiked(Long commentId, Long userId) {
        String key = COMMENT_LIKE_KEY + commentId + ":" + userId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    @Override
    public List<Map<String, Object>> getMyComments(Long userId, Integer page, Integer size) {
        LambdaQueryWrapper<Video> videoWrapper = new LambdaQueryWrapper<>();
        videoWrapper.eq(Video::getUserId, userId)
                    .select(Video::getId, Video::getTitle);
        List<Video> myVideos = videoMapper.selectList(videoWrapper);

        if (myVideos.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> myVideoIds = myVideos.stream().map(Video::getId).collect(Collectors.toList());
        Map<Long, String> videoTitleMap = myVideos.stream().collect(Collectors.toMap(Video::getId, v -> v.getTitle() != null ? v.getTitle() : "视频#" + v.getId()));

        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Comment::getVideoId, myVideoIds)
               .eq(Comment::getStatus, 1)
               .orderByDesc(Comment::getCreateTime);

        List<Comment> allComments = commentMapper.selectList(wrapper);

        int start = (page - 1) * size;
        int end = Math.min(start + size, allComments.size());
        if (start >= allComments.size()) {
            return new ArrayList<>();
        }
        List<Comment> pagedComments = allComments.subList(start, end);

        List<Map<String, Object>> result = new ArrayList<>();
        for (Comment comment : pagedComments) {
            Map<String, Object> commentMap = buildCommentMap(comment);
            commentMap.put("videoTitle", videoTitleMap.getOrDefault(comment.getVideoId(), "视频#" + comment.getVideoId()));
            result.add(commentMap);
        }

        return result;
    }
}
