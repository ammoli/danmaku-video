package com.danmaku.user.dubbo.provider;

import com.danmaku.common.model.dto.UserDTO;
import com.danmaku.common.model.response.UserResponse;
import com.danmaku.common.dubbo.service.UserDubboService;
import com.danmaku.user.service.UserFollowService;
import com.danmaku.user.service.impl.UserServiceImpl;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@DubboService(version = "1.0.0", protocol = "dubbo", interfaceName = "com.danmaku.common.dubbo.service.UserDubboService", register = true)
public class UserDubboProvider implements UserDubboService {

    @Autowired
    private UserServiceImpl userService;

    @Autowired
    private UserFollowService userFollowService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public UserDTO getUserById(Long userId) {
        UserResponse response = userService.getCurrentUser(userId);
        if (response == null) {
            return null;
        }
        UserDTO dto = new UserDTO();
        BeanUtils.copyProperties(response, dto);
        return dto;
    }

    @Override
    public UserDTO getUserByUsername(String username) {
        com.danmaku.user.entity.User user = userService.findByUsername(username);
        if (user == null) {
            return null;
        }
        UserDTO dto = new UserDTO();
        BeanUtils.copyProperties(user, dto);
        return dto;
    }

    @Override
    public boolean validatePassword(String username, String rawPassword) {
        com.danmaku.user.entity.User user = userService.findByUsername(username);
        if (user == null) {
            return false;
        }
        return passwordEncoder.matches(rawPassword, user.getPassword());
    }

    @Override
    public boolean existsByUsername(String username) {
        return userService.findByUsername(username) != null;
    }

    @Override
    public boolean existsById(Long userId) {
        try {
            UserResponse response = userService.getCurrentUser(userId);
            return response != null;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Long getFollowerCount(Long userId) {
        return userFollowService.getFollowerCount(userId);
    }

    @Override
    public Long getFollowingCount(Long userId) {
        return userFollowService.getFollowingCount(userId);
    }
}
