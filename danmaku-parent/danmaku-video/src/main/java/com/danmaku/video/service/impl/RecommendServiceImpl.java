package com.danmaku.video.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.danmaku.video.entity.Recommend;
import com.danmaku.video.mapper.RecommendMapper;
import com.danmaku.video.service.RecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RecommendServiceImpl implements RecommendService {

    @Autowired
    private RecommendMapper recommendMapper;

    @Override
    public List<Recommend> getActiveRecommends() {
        LambdaQueryWrapper<Recommend> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Recommend::getStatus, 1)
               .orderByAsc(Recommend::getSort);
        return recommendMapper.selectList(wrapper);
    }

    @Override
    public List<Recommend> getRecommendList(Integer page, Integer size) {
        LambdaQueryWrapper<Recommend> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Recommend::getCreateTime);
        return recommendMapper.selectList(wrapper);
    }

    @Override
    public Recommend addRecommend(Recommend recommend) {
        recommend.setCreateTime(LocalDateTime.now());
        recommend.setUpdateTime(LocalDateTime.now());
        if (recommend.getStatus() == null) recommend.setStatus(1);
        if (recommend.getSort() == null) recommend.setSort(0);
        if (recommend.getPosition() == null) recommend.setPosition(1);
        recommendMapper.insert(recommend);
        return recommend;
    }

    @Override
    public void removeRecommend(Long id) {
        recommendMapper.deleteById(id);
    }
}
