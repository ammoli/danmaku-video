package com.danmaku.video.service;

import com.danmaku.common.model.dto.VideoDTO;

import java.util.List;

public interface WatchHistoryService {

    void recordWatchHistory(Long userId, Long videoId);

    List<VideoDTO> getWatchHistory(Long userId, Integer page, Integer size);

    void clearWatchHistory(Long userId);

    void deleteWatchHistory(Long userId, Long videoId);
}
