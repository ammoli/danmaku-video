package com.danmaku.danmaku.dubbo.provider;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.danmaku.common.model.dto.DanmakuDTO;
import com.danmaku.common.model.request.SaveDanmakuRequest;
import com.danmaku.common.dubbo.service.DanmakuDubboService;
import com.danmaku.danmaku.entity.Danmaku;
import com.danmaku.danmaku.mapper.DanmakuMapper;
import com.danmaku.danmaku.service.DanmakuService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@DubboService(version = "1.0.0")
public class DanmakuDubboProvider implements DanmakuDubboService {

    @Autowired
    private DanmakuService danmakuService;

    @Autowired
    private DanmakuMapper danmakuMapper;

    @Override
    public List<DanmakuDTO> getDanmakuByVideoId(Long videoId) {
        return danmakuService.getDanmakuByVideoId(videoId);
    }

    @Override
    public List<DanmakuDTO> getDanmakuByVideoIdAndTimeRange(Long videoId, Float startTime, Float endTime) {
        return danmakuService.getDanmakuByTimeRange(videoId, startTime, endTime);
    }

    @Override
    public DanmakuDTO saveDanmaku(SaveDanmakuRequest request) {
        return danmakuService.saveDanmaku(request);
    }

    @Override
    public boolean deleteDanmaku(Long danmakuId, Long userId) {
        return danmakuService.deleteDanmaku(danmakuId, userId);
    }

    @Override
    public Long getDanmakuCount() {
        return danmakuMapper.selectCount(null);
    }

    @Override
    public Long getTodayDanmakuCount() {
        LambdaQueryWrapper<Danmaku> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(Danmaku::getCreateTime, LocalDate.now().atStartOfDay());
        return danmakuMapper.selectCount(wrapper);
    }

    @Override
    public List<Map<String, Object>> getDanmakuTrend(String period) {
        LambdaQueryWrapper<Danmaku> wrapper = new LambdaQueryWrapper<>();

        if ("today".equals(period)) {
            LocalDate today = LocalDate.now();
            wrapper.ge(Danmaku::getCreateTime, today.atStartOfDay());
        } else if ("7d".equals(period)) {
            LocalDate start = LocalDate.now().minusDays(6);
            wrapper.ge(Danmaku::getCreateTime, start.atStartOfDay());
        } else if ("30d".equals(period)) {
            LocalDate start = LocalDate.now().minusDays(29);
            wrapper.ge(Danmaku::getCreateTime, start.atStartOfDay());
        }

        wrapper.select(Danmaku::getCreateTime);
        List<Danmaku> list = danmakuMapper.selectList(wrapper);

        DateTimeFormatter formatter;
        if ("today".equals(period)) {
            formatter = DateTimeFormatter.ofPattern("HH:mm");
        } else if ("7d".equals(period)) {
            formatter = DateTimeFormatter.ofPattern("MM-dd");
        } else {
            formatter = DateTimeFormatter.ofPattern("MM-dd");
        }

        Map<String, Long> countMap = list.stream()
                .collect(Collectors.groupingBy(
                        d -> d.getCreateTime().format(formatter),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));

        List<Map<String, Object>> result = new ArrayList<>();
        countMap.forEach((date, count) -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("date", date);
            item.put("count", count);
            result.add(item);
        });

        return result;
    }
}
