package com.danmaku.video.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 视频实体类
 * 对应数据库中的video表，存储视频相关信息
 */
@Data
@TableName("video")
public class Video {

    /**
     * 视频ID，主键自增
     */
    @TableId(type = IdType.AUTO)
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
     * 标签，多个标签用逗号分隔
     */
    private String tags;

    /**
     * 观看次数
     */
    private Long viewCount;

    /**
     * 点赞数
     */
    private Long likeCount;

    /**
     * 收藏数
     */
    private Long favoriteCount;

    /**
     * 弹幕数
     */
    private Long danmakuCount;

    /**
     * 视频状态：0-待审核，1-已发布，2-已下架
     */
    private Integer status;

    /**
     * 待审核标题（修改审核时使用）
     */
    private String pendingTitle;

    /**
     * 待审核描述（修改审核时使用）
     */
    private String pendingDescription;

    /**
     * 待审核封面URL（修改审核时使用）
     */
    private String pendingCoverUrl;

    /**
     * 待审核分类ID（修改审核时使用）
     */
    private Long pendingCategoryId;

    /**
     * 待审核标签（修改审核时使用）
     */
    private String pendingTags;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
