package com.danmaku.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库中的user表，存储用户相关信息
 */
@Data
@TableName("user")
public class User {

    /**
     * 用户ID，主键自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 密码（加密后）
     */
    private String password;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 用户角色：0-普通用户，1-管理员
     */
    private Integer role;

    /**
     * 用户状态：0-禁用，1-正常
     */
    private Integer status;

    /**
     * 创作者状态：0-未申请，1-审核中，2-已通过，3-已拒绝
     */
    private Integer creatorStatus;

    /**
     * 个人简介
     */
    private String bio;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
