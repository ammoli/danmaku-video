package com.danmaku.user.service;

import com.danmaku.common.model.request.LoginRequest;
import com.danmaku.common.model.request.RegisterRequest;
import com.danmaku.common.model.response.LoginResponse;
import com.danmaku.common.model.response.UserResponse;

public interface UserService {

    LoginResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    UserResponse getCurrentUser(Long userId);

    UserResponse getUserById(Long userId);

    UserResponse updateUserInfo(Long userId, String avatar, String bio);

    void updateUsername(Long userId, String username);

    void updatePassword(Long userId, String oldPassword, String newPassword);

    void logout(Long userId);
}
  