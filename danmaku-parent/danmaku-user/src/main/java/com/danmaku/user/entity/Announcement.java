package com.danmaku.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("announcement")
public class Announcement {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String content;

    private Integer type;

    private Long userId;

    private Long relatedId;

    private Integer isRead;

    private Integer status;

    private Long publisherId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
