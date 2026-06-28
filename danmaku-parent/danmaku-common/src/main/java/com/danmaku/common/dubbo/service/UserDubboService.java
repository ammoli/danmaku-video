package com.danmaku.common.dubbo.service;

import com.danmaku.common.model.dto.UserDTO;

/**
 * 用户Dubbo服务接口
 * 提供跨服务调用的用户相关业务方法
 */
public interface UserDubboService {

    /**
     * 根据用户ID获取用户信息
     *
     * @param userId 用户ID
     * @return 用户DTO对象
     */
    UserDTO getUserById(Long userId);

    /**
     * 根据用户名获取用户信息
     *
     * @param username 用户名
     * @return 用户DTO对象
     */
    UserDTO getUserByUsername(String username);

    /**
     * 验证用户密码
     *
     * @param username    用户名
     * @param rawPassword 原始密码
     * @return 如果密码正确返回true，否则返回false
     */
    boolean validatePassword(String username, String rawPassword);

    /**
     * 检查用户名是否存在
     *
     * @param username 用户名
     * @return 如果存在返回true，否则返回false
     */
    boolean existsByUsername(String username);

    /**
     * 检查用户ID是否存在
     *
     * @param userId 用户ID
     * @return 如果存在返回true，否则返回false
     */
    boolean existsById(Long userId);

    /**
     * 获取用户的粉丝数
     *
     * @param userId 用户ID
     * @return 粉丝数
     */
    Long getFollowerCount(Long userId);

    /**
     * 获取用户的关注数
     *
     * @param userId 用户ID
     * @return 关注数
     */
    Long getFollowingCount(Long userId);
}
