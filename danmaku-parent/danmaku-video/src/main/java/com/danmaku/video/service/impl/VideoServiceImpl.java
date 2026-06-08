package com.danmaku.video.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.danmaku.common.exception.BusinessException;
import com.danmaku.video.service.VideoStatusDTO;
import com.danmaku.video.entity.Video;
import com.danmaku.video.entity.VideoLike;
import com.danmaku.video.entity.VideoFavorite;
import com.danmaku.video.mapper.VideoMapper;
import com.danmaku.video.mapper.VideoLikeMapper;
import com.danmaku.video.mapper.VideoFavoriteMapper;
import com.danmaku.video.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class VideoServiceImpl implements VideoService {

    @Autowired
    private VideoMapper videoMapper;

    @Autowired
    private VideoLikeMapper videoLikeMapper;

    @Autowired
    private VideoFavoriteMapper videoFavoriteMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String VIDEO_CACHE_KEY = "video:cache:";
    private static final String VIEW_COUNT_KEY = "video:view:";
    private static final String LIKE_COUNT_KEY = "video:like:";
    private static final String DANMAKU_COUNT_KEY = "video:danmaku:";

    @Override
    public Video getVideoById(Long videoId) {
        String cacheKey = VIDEO_CACHE_KEY + videoId;
        Video cached = (Video) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }
        Video video = videoMapper.selectById(videoId);
        if (video != null) {
            redisTemplate.opsForValue().set(cacheKey, video, 30, TimeUnit.MINUTES);
        }
        return video;
    }

    @Override
    public List<Video> getVideoList(Integer page, Integer size, Long categoryId) {
        Page<Video> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<Video> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Video::getStatus, 1);
        if (categoryId != null) {
            wrapper.eq(Video::getCategoryId, categoryId);
        }
        wrapper.orderByDesc(Video::getCreateTime);
        Page<Video> result = videoMapper.selectPage(pageInfo, wrapper);
        return result.getRecords();
    }

    @Override
    public List<Video> searchVideos(String keyword, Integer page, Integer size) {
        Page<Video> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<Video> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Video::getStatus, 1);
        wrapper.like(Video::getTitle, keyword);
        wrapper.orderByDesc(Video::getCreateTime);
        Page<Video> result = videoMapper.selectPage(pageInfo, wrapper);
        return result.getRecords();
    }

    @Override
    public Video saveVideo(Video video) {
        video.setViewCount(0L);
        video.setLikeCount(0L);
        video.setDanmakuCount(0L);
        video.setStatus(0);
        videoMapper.insert(video);
        return video;
    }

    @Override
    public Video updateVideo(Long videoId, Video video) {
        return updateVideo(videoId, video, null, null);
    }

    @Override
    public Video updateVideo(Long videoId, Video video, Long userId, Integer role) {
        Video existing = videoMapper.selectById(videoId);
        if (existing == null) {
            throw new BusinessException(404, "视频不存在");
        }
        boolean isAdmin = role != null && role == com.danmaku.common.constant.AuthConstants.ROLE_ADMIN;
        if (!isAdmin && !existing.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权限修改");
        }

        if (existing.getStatus() != null && existing.getStatus() == 1) {
            existing.setPendingTitle(video.getTitle() != null ? video.getTitle() : existing.getTitle());
            existing.setPendingDescription(video.getDescription() != null ? video.getDescription() : existing.getDescription());
            existing.setPendingCoverUrl(video.getCoverUrl() != null ? video.getCoverUrl() : existing.getCoverUrl());
            existing.setPendingCategoryId(video.getCategoryId() != null ? video.getCategoryId() : existing.getCategoryId());
            existing.setPendingTags(video.getTags() != null ? video.getTags() : existing.getTags());
            existing.setStatus(3);
        } else {
            if (video.getTitle() != null) {
                existing.setTitle(video.getTitle());
            }
            if (video.getDescription() != null) {
                existing.setDescription(video.getDescription());
            }
            if (video.getCoverUrl() != null) {
                existing.setCoverUrl(video.getCoverUrl());
            }
            if (video.getTags() != null) {
                existing.setTags(video.getTags());
            }
            if (video.getCategoryId() != null) {
                existing.setCategoryId(video.getCategoryId());
            }
        }
        videoMapper.updateById(existing);
        redisTemplate.delete(VIDEO_CACHE_KEY + videoId);
        return existing;
    }

    @Override
    public void deleteVideo(Long videoId) {
        deleteVideo(videoId, null, null);
    }

    @Override
    public void deleteVideo(Long videoId, Long userId, Integer role) {
        Video video = videoMapper.selectById(videoId);
        if (video == null) {
            throw new BusinessException(404, "视频不存在");
        }
        boolean isAdmin = role != null && role == com.danmaku.common.constant.AuthConstants.ROLE_ADMIN;
        if (!isAdmin && !video.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权限删除");
        }
        videoMapper.deleteById(videoId);
        redisTemplate.delete(VIDEO_CACHE_KEY + videoId);
    }

    @Override
    public void incrementViewCount(Long videoId) {
        String key = VIEW_COUNT_KEY + videoId;
        Long newCount = redisTemplate.opsForValue().increment(key);
        if (newCount != null && newCount % 10 == 0) {
            Video video = videoMapper.selectById(videoId);
            if (video != null) {
                video.setViewCount(newCount);
                videoMapper.updateById(video);
            }
        }
    }

    @Override
    public void incrementLikeCount(Long videoId) {
        String key = LIKE_COUNT_KEY + videoId;
        Long newCount = redisTemplate.opsForValue().increment(key);
        if (newCount != null) {
            Video video = videoMapper.selectById(videoId);
            if (video != null) {
                video.setLikeCount(newCount);
                videoMapper.updateById(video);
            }
        }
    }

    @Override
    public void incrementDanmakuCount(Long videoId) {
        String key = DANMAKU_COUNT_KEY + videoId;
        Long newCount = redisTemplate.opsForValue().increment(key);
        if (newCount != null && newCount == 1) {
            Video video = videoMapper.selectById(videoId);
            if (video != null) {
                redisTemplate.opsForValue().set(key, video.getDanmakuCount() != null ? video.getDanmakuCount() + 1 : 1);
            }
        }
        Video video = videoMapper.selectById(videoId);
        if (video != null) {
            video.setDanmakuCount(video.getDanmakuCount() != null ? video.getDanmakuCount() + 1 : 1);
            videoMapper.updateById(video);
        }
    }

    @Override
    public void decrementDanmakuCount(Long videoId) {
        String key = DANMAKU_COUNT_KEY + videoId;
        Long current = (Long) redisTemplate.opsForValue().get(key);
        if (current != null && current > 0) {
            redisTemplate.opsForValue().decrement(key);
        }
        Video video = videoMapper.selectById(videoId);
        if (video != null && video.getDanmakuCount() != null && video.getDanmakuCount() > 0) {
            video.setDanmakuCount(video.getDanmakuCount() - 1);
            videoMapper.updateById(video);
        }
    }

    @Override
    public List<Video> getMyLikes(Long userId, Integer page, Integer size) {
        Page<VideoLike> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<VideoLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VideoLike::getUserId, userId);
        wrapper.orderByDesc(VideoLike::getCreateTime);
        Page<VideoLike> result = videoLikeMapper.selectPage(pageInfo, wrapper);

        List<Video> videos = new java.util.ArrayList<>();
        for (VideoLike like : result.getRecords()) {
            Video video = videoMapper.selectById(like.getVideoId());
            if (video != null) {
                videos.add(video);
            }
        }
        return videos;
    }

    @Override
    public List<Video> getMyFavorites(Long userId, Integer page, Integer size) {
        Page<VideoFavorite> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<VideoFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VideoFavorite::getUserId, userId);
        wrapper.orderByDesc(VideoFavorite::getCreateTime);
        Page<VideoFavorite> result = videoFavoriteMapper.selectPage(pageInfo, wrapper);

        List<Video> videos = new java.util.ArrayList<>();
        for (VideoFavorite favorite : result.getRecords()) {
            Video video = videoMapper.selectById(favorite.getVideoId());
            if (video != null) {
                videos.add(video);
            }
        }
        return videos;
    }

    @Override
    public List<Video> getMyVideos(Long userId, Integer page, Integer size) {
        Page<Video> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<Video> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Video::getUserId, userId);
        wrapper.orderByDesc(Video::getCreateTime);
        Page<Video> result = videoMapper.selectPage(pageInfo, wrapper);
        return result.getRecords();
    }

    @Override
    public List<Video> getHotVideos(Integer page, Integer size, Long categoryId) {
        Page<Video> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<Video> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Video::getStatus, 1);
        if (categoryId != null) {
            wrapper.eq(Video::getCategoryId, categoryId);
        }
        wrapper.orderByDesc(Video::getViewCount);
        Page<Video> result = videoMapper.selectPage(pageInfo, wrapper);
        return result.getRecords();
    }

    @Override
    public List<Video> getVideosByUserId(Long userId) {
        LambdaQueryWrapper<Video> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Video::getUserId, userId);
        wrapper.eq(Video::getStatus, 1);
        wrapper.orderByDesc(Video::getCreateTime);
        return videoMapper.selectList(wrapper);
    }

    @Override
    public void likeVideo(Long videoId, Long userId) {
        Video video = videoMapper.selectById(videoId);
        if (video == null) {
            throw new BusinessException(404, "视频不存在");
        }

        LambdaQueryWrapper<VideoLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VideoLike::getVideoId, videoId).eq(VideoLike::getUserId, userId);
        VideoLike existingLike = videoLikeMapper.selectOne(wrapper);
        if (existingLike != null) {
            throw new BusinessException(400, "已经点赞过了");
        }

        VideoLike videoLike = new VideoLike();
        videoLike.setVideoId(videoId);
        videoLike.setUserId(userId);
        videoLike.setCreateTime(java.time.LocalDateTime.now());
        videoLikeMapper.insert(videoLike);

        video.setLikeCount(video.getLikeCount() == null ? 1 : video.getLikeCount() + 1);
        videoMapper.updateById(video);

        redisTemplate.delete(VIDEO_CACHE_KEY + videoId);
    }

    @Override
    public void unlikeVideo(Long videoId, Long userId) {
        Video video = videoMapper.selectById(videoId);
        if (video == null) {
            throw new BusinessException(404, "视频不存在");
        }

        LambdaQueryWrapper<VideoLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VideoLike::getVideoId, videoId).eq(VideoLike::getUserId, userId);
        VideoLike existingLike = videoLikeMapper.selectOne(wrapper);
        if (existingLike == null) {
            throw new BusinessException(400, "还没有点赞");
        }

        videoLikeMapper.deleteById(existingLike.getId());

        video.setLikeCount(video.getLikeCount() == null || video.getLikeCount() <= 0 ? 0 : video.getLikeCount() - 1);
        videoMapper.updateById(video);

        redisTemplate.delete(VIDEO_CACHE_KEY + videoId);
    }

    @Override
    public void favoriteVideo(Long videoId, Long userId) {
        Video video = videoMapper.selectById(videoId);
        if (video == null) {
            throw new BusinessException(404, "视频不存在");
        }

        LambdaQueryWrapper<VideoFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VideoFavorite::getVideoId, videoId).eq(VideoFavorite::getUserId, userId);
        VideoFavorite existingFavorite = videoFavoriteMapper.selectOne(wrapper);
        if (existingFavorite != null) {
            throw new BusinessException(400, "已经收藏过了");
        }

        VideoFavorite videoFavorite = new VideoFavorite();
        videoFavorite.setVideoId(videoId);
        videoFavorite.setUserId(userId);
        videoFavorite.setCreateTime(java.time.LocalDateTime.now());
        videoFavoriteMapper.insert(videoFavorite);

        video.setFavoriteCount(video.getFavoriteCount() == null ? 1 : video.getFavoriteCount() + 1);
        videoMapper.updateById(video);

        redisTemplate.delete(VIDEO_CACHE_KEY + videoId);
    }

    @Override
    public void unfavoriteVideo(Long videoId, Long userId) {
        Video video = videoMapper.selectById(videoId);
        if (video == null) {
            throw new BusinessException(404, "视频不存在");
        }

        LambdaQueryWrapper<VideoFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VideoFavorite::getVideoId, videoId).eq(VideoFavorite::getUserId, userId);
        VideoFavorite existingFavorite = videoFavoriteMapper.selectOne(wrapper);
        if (existingFavorite == null) {
            throw new BusinessException(400, "还没有收藏");
        }

        videoFavoriteMapper.deleteById(existingFavorite.getId());

        video.setFavoriteCount(video.getFavoriteCount() == null || video.getFavoriteCount() <= 0 ? 0 : video.getFavoriteCount() - 1);
        videoMapper.updateById(video);

        redisTemplate.delete(VIDEO_CACHE_KEY + videoId);
    }

    @Override
    public VideoStatusDTO getVideoStatus(Long videoId, Long userId) {
        VideoStatusDTO status = new VideoStatusDTO();
        status.setIsLiked(false);
        status.setIsFavorited(false);

        if (userId == null) {
            return status;
        }

        LambdaQueryWrapper<VideoLike> likeWrapper = new LambdaQueryWrapper<>();
        likeWrapper.eq(VideoLike::getVideoId, videoId).eq(VideoLike::getUserId, userId);
        status.setIsLiked(videoLikeMapper.exists(likeWrapper));

        LambdaQueryWrapper<VideoFavorite> favoriteWrapper = new LambdaQueryWrapper<>();
        favoriteWrapper.eq(VideoFavorite::getVideoId, videoId).eq(VideoFavorite::getUserId, userId);
        status.setIsFavorited(videoFavoriteMapper.exists(favoriteWrapper));

        return status;
    }
}
