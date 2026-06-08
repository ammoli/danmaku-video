package com.danmaku.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.danmaku.common.exception.BusinessException;
import com.danmaku.common.model.dto.UserDTO;
import com.danmaku.common.model.request.LoginRequest;
import com.danmaku.common.model.request.RegisterRequest;
import com.danmaku.common.model.response.LoginResponse;
import com.danmaku.common.model.response.UserResponse;
import com.danmaku.common.util.JwtUtil;
import com.danmaku.user.entity.User;
import com.danmaku.user.mapper.UserMapper;
import com.danmaku.user.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public LoginResponse register(RegisterRequest request) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, request.getEmail());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(400, "该邮箱已注册");
        }

        String defaultUsername = "user_" + System.currentTimeMillis();
        while (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, defaultUsername)) > 0) {
            defaultUsername = "user_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setUsername(defaultUsername);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(0);
        user.setStatus(1);
        userMapper.insert(user);

        return buildLoginResponse(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = findByEmail(request.getUsername());
        if (user == null) {
            user = findByUsername(request.getUsername());
        }
        if (user == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用");
        }

        return buildLoginResponse(user);
    }

    public User findByEmail(String email) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        return userMapper.selectOne(wrapper);
    }

    @Override
    public UserResponse getCurrentUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return convertToResponse(user);
    }

    @Override
    public UserResponse getUserById(Long userId) {
        return getCurrentUser(userId);
    }

    @Override
    public UserResponse updateUserInfo(Long userId, String avatar, String bio) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if (avatar != null) {
            user.setAvatar(avatar);
        }
        if (bio != null) {
            user.setBio(bio);
        }
        userMapper.updateById(user);
        return convertToResponse(user);
    }

    @Override
    public void updateUsername(Long userId, String username) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if (username == null || username.length() < 4 || username.length() > 20) {
            throw new BusinessException(400, "用户名为4-20个字符");
        }
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username).ne(User::getId, userId);
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(400, "用户名已存在");
        }
        user.setUsername(username);
        userMapper.updateById(user);
    }

    public User findByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return userMapper.selectOne(wrapper);
    }

    private LoginResponse buildLoginResponse(User user) {
        String token = JwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 将Token存入Redis，有效期24小时
        String redisKey = "user:token:" + user.getId();
        redisTemplate.opsForValue().set(redisKey, token, 24, TimeUnit.HOURS);

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setRole(user.getRole());
        return response;
    }

    private UserResponse convertToResponse(User user) {
        UserResponse response = new UserResponse();
        BeanUtils.copyProperties(user, response);
        return response;
    }

    @Override
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException(400, "原密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }

    @Override
    public void logout(Long userId) {
        String redisKey = "user:token:" + userId;
        redisTemplate.delete(redisKey);
    }
}
