package com.danmaku.danmaku.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.danmaku.common.model.dto.DanmakuDTO;
import com.danmaku.common.model.request.SaveDanmakuRequest;

import java.util.List;

public interface DanmakuService {

    List<DanmakuDTO> getDanmakuByVideoId(Long videoId);

    List<DanmakuDTO> getDanmakuByTimeRange(Long videoId, Float startTime, Float endTime);

    DanmakuDTO saveDanmaku(SaveDanmakuRequest request);

    boolean deleteDanmaku(Long danmakuId, Long userId);

    boolean deleteDanmaku(Long danmakuId, Long userId, Integer role);

    List<DanmakuDTO> getDanmakuByUserId(Long userId, Integer page, Integer size);

    Page<DanmakuDTO> getDanmakuListForAdmin(Long videoId, String content, Integer page, Integer size);
}
