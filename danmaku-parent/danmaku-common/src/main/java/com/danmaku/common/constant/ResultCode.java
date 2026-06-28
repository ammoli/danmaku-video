package com.danmaku.common.constant;

/**
 * 业务响应码枚举
 * 统一管理业务错误码，前端可按 code 路由处理（不再依赖 message 字符串匹配）
 *
 * 编码规范：
 *   4xxxx  业务类错误
 *   5xxxx  服务类错误
 *   40xx   用户/账号相关
 *   41xx   关注/粉丝相关
 *   42xx   作品/视频相关
 *   43xx   评论/弹幕相关
 *   44xx   私信/通知相关
 */
public enum ResultCode {

    SUCCESS(200, "success"),

    // 通用 4xx
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "资源冲突"),

    // 用户/账号 40xx
    USER_NOT_FOUND(4000, "用户不存在"),
    USERNAME_OR_PASSWORD_ERROR(4001, "用户名或密码错误"),
    USER_ALREADY_EXISTS(4002, "用户已存在"),

    // 关注/粉丝 41xx
    FOLLOW_SELF(4100, "不能关注自己"),
    ALREADY_FOLLOWED(4101, "已经关注过了"),
    NOT_FOLLOWED_YET(4102, "还没有关注该用户"),

    // 通用 5xx
    INTERNAL_ERROR(500, "服务器内部错误");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
