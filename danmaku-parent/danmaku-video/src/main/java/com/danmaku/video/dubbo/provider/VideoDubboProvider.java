package com.danmaku.video.dubbo.provider;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.danmaku.common.model.dto.VideoDTO;
import com.danmaku.common.dubbo.service.VideoDubboService;
import com.danmaku.video.entity.Comment;
import com.danmaku.video.entity.Video;
import com.danmaku.video.entity.VideoFavorite;
import com.danmaku.video.mapper.CommentMapper;
import com.danmaku.video.mapper.VideoFavoriteMapper;
import com.danmaku.video.mapper.VideoMapper;
import com.danmaku.video.service.VideoService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@DubboService(version = "1.0.0")
public class VideoDubboProvider implements VideoDubboService {

    @Autowired
    private VideoService videoService;

    @Autowired
    private VideoMapper videoMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private VideoFavoriteMapper videoFavoriteMapper;

    @Override
    public VideoDTO getVideoById(Long videoId) {
        Video video = videoService.getVideoById(videoId);
        if (video == null) {
            return null;
        }
        VideoDTO dto = new VideoDTO();
        BeanUtils.copyProperties(video, dto);
        return dto;
    }

    @Override
    public boolean existsById(Long videoId) {
        return videoService.getVideoById(videoId) != null;
    }

    @Override
    public void incrementViewCount(Long videoId) {
        videoService.incrementViewCount(videoId);
    }

    @Override
    public void incrementLikeCount(Long videoId) {
        videoService.incrementLikeCount(videoId);
    }

    @Override
    public void incrementDanmakuCount(Long videoId) {
        videoService.incrementDanmakuCount(videoId);
    }

    @Override
    public void decrementDanmakuCount(Long videoId) {
        videoService.decrementDanmakuCount(videoId);
    }

    @Override
    public List<VideoDTO> getVideosByUserId(Long userId) {
        List<Video> videos = videoService.getMyVideos(userId, 1, 100);
        List<VideoDTO> dtoList = new ArrayList<>();
        if (videos != null) {
            for (Video video : videos) {
                VideoDTO dto = new VideoDTO();
                BeanUtils.copyProperties(video, dto);
                dtoList.add(dto);
            }
        }
        return dtoList;
    }

    @Override
    public Long getVideoCount() {
        return videoMapper.selectCount(null);
    }

    @Override
    public Long getCommentCountByUserId(Long userId) {
        LambdaQueryWrapper<Video> videoWrapper = new LambdaQueryWrapper<>();
        videoWrapper.select(Video::getId).eq(Video::getUserId, userId);
        List<Long> videoIds = videoMapper.selectList(videoWrapper)
                .stream().map(Video::getId).collect(Collectors.toList());
        if (videoIds.isEmpty()) return 0L;
        LambdaQueryWrapper<Comment> commentWrapper = new LambdaQueryWrapper<>();
        commentWrapper.in(Comment::getVideoId, videoIds).eq(Comment::getStatus, 1);
        return commentMapper.selectCount(commentWrapper);
    }

    @Override
    public Long getFavoriteCountByUserId(Long userId) {
        LambdaQueryWrapper<Video> videoWrapper = new LambdaQueryWrapper<>();
        videoWrapper.select(Video::getId).eq(Video::getUserId, userId);
        List<Long> videoIds = videoMapper.selectList(videoWrapper)
                .stream().map(Video::getId).collect(Collectors.toList());
        if (videoIds.isEmpty()) return 0L;
        LambdaQueryWrapper<VideoFavorite> favWrapper = new LambdaQueryWrapper<>();
        favWrapper.in(VideoFavorite::getVideoId, videoIds);
        return videoFavoriteMapper.selectCount(favWrapper);
    }

    @Override
    public Long getTodayVideoCount() {
        LambdaQueryWrapper<Video> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(Video::getCreateTime, java.time.LocalDate.now().atStartOfDay());
        return videoMapper.selectCount(wrapper);
    }

    @Override
    public Long getTotalViewCount() {
        return videoMapper.selectList(null)
                .stream()
                .mapToLong(Video::getViewCount)
                .sum();
    }

    @Override
    public List<Map<String, Object>> getTopVideos(Integer limit) {
        LambdaQueryWrapper<Video> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Video::getViewCount);
        if (limit != null) {
            wrapper.last("LIMIT " + limit);
        }
        List<Video> videos = videoMapper.selectList(wrapper);
        return videos.stream().map(video -> {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", video.getId());
            map.put("title", video.getTitle());
            map.put("author", "");
            map.put("danmakuCount", video.getDanmakuCount());
            map.put("viewCount", video.getViewCount());
            return map;
        }).collect(Collectors.toList());
    }
}
