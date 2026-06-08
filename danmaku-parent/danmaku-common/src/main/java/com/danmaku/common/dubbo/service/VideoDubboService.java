package com.danmaku.common.dubbo.service;

import com.danmaku.common.model.dto.VideoDTO;

import java.util.List;
import java.util.Map;

/**
 * 视频Dubbo服务接口
 * 提供跨服务调用的视频相关业务方法
 */
public interface VideoDubboService {

    /**
     * 根据视频ID获取视频信息
     *
     * @param videoId 视频ID
     * @return 视频DTO对象
     */
    VideoDTO getVideoById(Long videoId);

    /**
     * 检查视频是否存在
     *
     * @param videoId 视频ID
     * @return 如果存在返回true，否则返回false
     */
    boolean existsById(Long videoId);

    /**
     * 增加视频观看次数
     *
     * @param videoId 视频ID
     */
    void incrementViewCount(Long videoId);

    /**
     * 增加视频点赞数
     *
     * @param videoId 视频ID
     */
    void incrementLikeCount(Long videoId);

    /**
     * 增加视频弹幕数
     *
     * @param videoId 视频ID
     */
    void incrementDanmakuCount(Long videoId);

    /**
     * 减少视频弹幕数
     *
     * @param videoId 视频ID
     */
    void decrementDanmakuCount(Long videoId);

    /**
     * 根据用户ID获取该用户上传的视频列表
     *
     * @param userId 用户ID
     * @return 视频DTO列表
     */
    List<VideoDTO> getVideosByUserId(Long userId);

    /**
     * 获取视频总数
     *
     * @return 视频总数
     */
    Long getVideoCount();

    /**
     * 根据用户ID获取该用户的评论数
     *
     * @param userId 用户ID
     * @return 评论数
     */
    Long getCommentCountByUserId(Long userId);

    /**
     * 根据用户ID获取该用户的收藏数
     *
     * @param userId 用户ID
     * @return 收藏数
     */
    Long getFavoriteCountByUserId(Long userId);

    /**
     * 获取今日上传的视频数
     *
     * @return 今日视频数
     */
    Long getTodayVideoCount();

    /**
     * 获取总观看次数
     *
     * @return 总观看次数
     */
    Long getTotalViewCount();

    /**
     * 获取热门视频列表
     *
     * @param limit 限制数量
     * @return 热门视频列表，包含视频信息和统计数据
     */
    List<Map<String, Object>> getTopVideos(Integer limit);
}
