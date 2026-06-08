package com.danmaku.user.controller;

import com.danmaku.common.model.request.LoginRequest;
import com.danmaku.common.model.request.RegisterRequest;
import com.danmaku.common.model.response.LoginResponse;
import com.danmaku.common.model.response.UserResponse;
import com.danmaku.common.util.RespResult;
import com.danmaku.user.service.UserService;
import com.danmaku.user.util.FileUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private FileUtil fileUtil;

    @PostMapping("/register")
    public RespResult<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        return RespResult.success(userService.register(request));
    }

    @PostMapping("/login")
    public RespResult<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return RespResult.success(userService.login(request));
    }

    @GetMapping("/info")
    public RespResult<UserResponse> getCurrentUser(@RequestHeader("X-User-Id") Long userId) {
        return RespResult.success(userService.getCurrentUser(userId));
    }

    @GetMapping("/{id}")
    public RespResult<UserResponse> getUserById(@PathVariable Long id) {
        return RespResult.success(userService.getUserById(id));
    }

    @PostMapping("/avatar")
    public RespResult<UserResponse> uploadAvatar(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam("file") MultipartFile file) {
        try {
            String avatarUrl = fileUtil.uploadAvatar(file);
            return RespResult.success(userService.updateUserInfo(userId, avatarUrl, null));
        } catch (Exception e) {
            return RespResult.fail("头像上传失败: " + e.getMessage());
        }
    }

    @PutMapping("/info")
    public RespResult<UserResponse> updateUserInfo(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(required = false) String avatar,
            @RequestParam(required = false) String bio) {
        return RespResult.success(userService.updateUserInfo(userId, avatar, bio));
    }

    @PutMapping("/username")
    public RespResult<Void> updateUsername(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam String username) {
        userService.updateUsername(userId, username);
        return RespResult.success();
    }

    @PutMapping("/password")
    public RespResult<Void> updatePassword(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {
        userService.updatePassword(userId, oldPassword, newPassword);
        return RespResult.success();
    }

    @PostMapping("/logout")
    public RespResult<Void> logout(@RequestHeader("X-User-Id") Long userId) {
        userService.logout(userId);
        return RespResult.success();
    }
}
