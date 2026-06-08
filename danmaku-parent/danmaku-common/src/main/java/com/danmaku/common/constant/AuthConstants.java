package com.danmaku.common.constant;

/**
 * 认证常量类
 * 定义与认证、授权相关的常量
 */
public class AuthConstants {

    /**
     * Token在HTTP头中的名称
     */
    public static final String TOKEN_HEADER = "Authorization";

    /**
     * Token前缀
     */
    public static final String TOKEN_PREFIX = "Bearer ";

    /**
     * Token过期时间（24小时）
     */
    public static final Long TOKEN_EXPIRE_TIME = 24 * 60 * 60 * 1000L;

    /**
     * JWT签名密钥
     */
    public static final String JWT_SECRET = "danmaku-secret-key-for-graduation-design-2024";

    /**
     * Redis中用户信息的键前缀
     */
    public static final String REDIS_USER_KEY_PREFIX = "user:info:";

    /**
     * Redis中用户Token的键前缀
     */
    public static final String REDIS_TOKEN_KEY_PREFIX = "user:token:";

    /**
     * Redis中管理员Token的键前缀
     */
    public static final String ADMIN_TOKEN_PREFIX = "admin:token:";

    /**
     * 普通用户角色
     */
    public static final Integer ROLE_USER = 0;

    /**
     * 管理员角色
     */
    public static final Integer ROLE_ADMIN = 1;

    /**
     * 正常状态
     */
    public static final Integer STATUS_NORMAL = 1;

    /**
     * 禁用状态
     */
    public static final Integer STATUS_DISABLED = 0;

    /**
     * 私有构造函数，防止实例化
     */
    private AuthConstants() {
    }
}
