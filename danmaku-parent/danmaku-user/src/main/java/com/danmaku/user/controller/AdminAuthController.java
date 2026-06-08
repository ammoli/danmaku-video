package com.danmaku.user.controller;

import com.danmaku.common.constant.AuthConstants;
import com.danmaku.common.exception.BusinessException;
import com.danmaku.common.model.request.AdminLoginRequest;
import com.danmaku.common.model.response.AdminLoginResponse;
import com.danmaku.common.util.JwtUtil;
import com.danmaku.common.util.RespResult;
import com.danmaku.user.entity.User;
import com.danmaku.user.mapper.UserMapper;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/admin")
public class AdminAuthController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public RespResult<AdminLoginResponse> login(@Valid @RequestBody AdminLoginRequest request) {
        User user = userMapper.selectByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        if (user.getRole() != AuthConstants.ROLE_ADMIN) {
            throw new BusinessException(403, "非管理员账户无法登录后台");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException(403, "账户已被禁用");
        }

        String token = JwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        redisTemplate.opsForValue().set(
                AuthConstants.ADMIN_TOKEN_PREFIX + user.getId(),
                token,
                AuthConstants.TOKEN_EXPIRE_TIME,
                TimeUnit.SECONDS
        );

        AdminLoginResponse response = new AdminLoginResponse();
        response.setToken(token);
        response.setAdmin(new AdminLoginResponse.AdminInfo(
                user.getId(),
                user.getUsername(),
                user.getAvatar()
        ));

        return RespResult.success(response);
    }

    @PostMapping("/logout")
    public RespResult<Void> logout(@RequestHeader("X-User-Id") Long userId) {
        redisTemplate.delete(AuthConstants.ADMIN_TOKEN_PREFIX + userId);
        return RespResult.success();
    }

    @GetMapping("/info")
    public RespResult<AdminLoginResponse.AdminInfo> getAdminInfo(@RequestHeader("X-User-Id") Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return RespResult.success(new AdminLoginResponse.AdminInfo(
                user.getId(),
                user.getUsername(),
                user.getAvatar()
        ));
    }

    @PutMapping("/info")
    public RespResult<Void> updateAdminInfo(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody java.util.Map<String, String> body) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if (body.containsKey("avatar")) {
            user.setAvatar(body.get("avatar"));
        }
        userMapper.updateById(user);
        return RespResult.success();
    }

    @PutMapping("/password")
    public RespResult<Void> updatePassword(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody java.util.Map<String, String> body) {
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");
        if (oldPassword == null || newPassword == null) {
            throw new BusinessException(400, "参数不完整");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException(400, "原密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
        return RespResult.success();
    }
}
