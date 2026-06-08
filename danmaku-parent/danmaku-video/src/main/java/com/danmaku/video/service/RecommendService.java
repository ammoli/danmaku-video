package com.danmaku.video.service;

import com.danmaku.video.entity.Recommend;

import java.util.List;

public interface RecommendService {

    List<Recommend> getActiveRecommends();

    List<Recommend> getRecommendList(Integer page, Integer size);

    Recommend addRecommend(Recommend recommend);

    void removeRecommend(Long id);
}
