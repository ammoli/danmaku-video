package com.danmaku.common.model.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 弹幕数据传输对象
 * 用于跨服务传递弹幕信息
 */
@Data
public class DanmakuDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 弹幕ID
     */
    private Long id;

    /**
     * 视频ID
     */
    private Long videoId;

    /**
     * 发送用户ID
     */
    private Long userId;

    /**
     * 发送用户名
     */
    private String username;

    /**
     * 弹幕内容
     */
    private String content;

    /**
     * 弹幕颜色，格式为#RRGGBB
     */
    private String color;

    /**
     * 弹幕位置：1-顶部，2-底部，3-滚动
     */
    private Integer position;

    /**
     * 弹幕在视频中的时间点（秒）
     */
    private BigDecimal timePoint;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
