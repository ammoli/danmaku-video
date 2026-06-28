package com.danmaku.common.model.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 视频数据传输对象
 * 用于跨服务传递视频信息
 */
@Data
public class VideoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 视频ID
     */
    private Long id;

    /**
     * 上传者用户ID
     */
    private Long userId;

    /**
     * 视频标题
     */
    private String title;

    /**
     * 视频描述
     */
    private String description;

    /**
     * 封面图片URL
     */
    private String coverUrl;

    /**
     * 视频文件URL
     */
    private String videoUrl;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 观看次数
     */
    private Long viewCount;

    /**
     * 点赞数
     */
    private Long likeCount;

    /**
     * 弹幕数
     */
    private Long danmakuCount;

    /**
     * 视频状态：0-待审核，1-已发布，2-已下架
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 上传用户名
     */
    private String username;

    /**
     * 上传用户昵称
     */
    private String nickname;

    /**
     * 上传用户头像URL
     */
    private String avatar;

    /**
     * 收藏数
     */
    private Long favoriteCount;

    /**
     * 最近观看时间（仅观看历史列表使用）
     */
    private LocalDateTime watchTime;
}
