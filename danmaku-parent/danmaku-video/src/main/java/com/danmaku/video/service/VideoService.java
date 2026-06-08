package com.danmaku.video.service;

import com.danmaku.video.entity.Video;

import java.util.List;

public interface VideoService {

    Video getVideoById(Long videoId);

    List<Video> getVideoList(Integer page, Integer size, Long categoryId);

    List<Video> searchVideos(String keyword, Integer page, Integer size);

    Video saveVideo(Video video);

    Video updateVideo(Long videoId, Video video);

    Video updateVideo(Long videoId, Video video, Long userId, Integer role);

    void deleteVideo(Long videoId);

    void deleteVideo(Long videoId, Long userId, Integer role);

    void incrementViewCount(Long videoId);

    void incrementLikeCount(Long videoId);

    void incrementDanmakuCount(Long videoId);

    void decrementDanmakuCount(Long videoId);

    List<Video> getMyLikes(Long userId, Integer page, Integer size);

    List<Video> getMyFavorites(Long userId, Integer page, Integer size);

    List<Video> getMyVideos(Long userId, Integer page, Integer size);

    List<Video> getVideosByUserId(Long userId);

    List<Video> getHotVideos(Integer page, Integer size, Long categoryId);

    void likeVideo(Long videoId, Long userId);

    void unlikeVideo(Long videoId, Long userId);

    void favoriteVideo(Long videoId, Long userId);

    void unfavoriteVideo(Long videoId, Long userId);

    VideoStatusDTO getVideoStatus(Long videoId, Long userId);
}
