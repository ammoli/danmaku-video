package com.danmaku.common.dubbo.service;

import com.danmaku.common.model.dto.DanmakuDTO;
import com.danmaku.common.model.request.SaveDanmakuRequest;

import java.util.List;
import java.util.Map;

/**
 * 弹幕Dubbo服务接口
 * 提供跨服务调用的弹幕相关业务方法
 */
public interface DanmakuDubboService {

    /**
     * 根据视频ID获取该视频的所有弹幕
     *
     * @param videoId 视频ID
     * @return 弹幕DTO列表
     */
    List<DanmakuDTO> getDanmakuByVideoId(Long videoId);

    /**
     * 根据视频ID和时间范围获取弹幕
     *
     * @param videoId   视频ID
     * @param startTime 开始时间（秒）
     * @param endTime   结束时间（秒）
     * @return 弹幕DTO列表
     */
    List<DanmakuDTO> getDanmakuByVideoIdAndTimeRange(Long videoId, Float startTime, Float endTime);

    /**
     * 保存弹幕
     *
     * @param request 保存弹幕请求对象
     * @return 保存后的弹幕DTO对象
     */
    DanmakuDTO saveDanmaku(SaveDanmakuRequest request);

    /**
     * 删除弹幕
     *
     * @param danmakuId 弹幕ID
     * @param userId    用户ID
     * @return 如果删除成功返回true，否则返回false
     */
    boolean deleteDanmaku(Long danmakuId, Long userId);

    /**
     * 获取弹幕总数
     *
     * @return 弹幕总数
     */
    Long getDanmakuCount();

    /**
     * 获取今日弹幕数
     *
     * @return 今日弹幕数
     */
    Long getTodayDanmakuCount();

    /**
     * 获取弹幕趋势数据
     *
     * @param period 时间周期：day-日，week-周，month-月
     * @return 趋势数据列表，包含时间和数量
     */
    List<Map<String, Object>> getDanmakuTrend(String period);
}
