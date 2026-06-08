package com.danmaku.user.controller;

import com.danmaku.common.model.response.UserResponse;
import com.danmaku.common.util.RespResult;
import com.danmaku.user.service.UserFollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user/follow")
public class UserFollowController {

    @Autowired
    private UserFollowService userFollowService;

    @PostMapping("/{targetUserId}")
    public RespResult<Void> followUser(
            @PathVariable Long targetUserId,
            @RequestHeader("X-User-Id") Long userId) {
        userFollowService.followUser(userId, targetUserId);
        return RespResult.success();
    }

    @DeleteMapping("/{targetUserId}")
    public RespResult<Void> unfollowUser(
            @PathVariable Long targetUserId,
            @RequestHeader("X-User-Id") Long userId) {
        userFollowService.unfollowUser(userId, targetUserId);
        return RespResult.success();
    }

    @GetMapping("/following/{userId}")
    public RespResult<List<UserResponse>> getFollowingList(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return RespResult.success(userFollowService.getFollowingList(userId, page, size));
    }

    @GetMapping("/followers/{userId}")
    public RespResult<List<UserResponse>> getFollowerList(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return RespResult.success(userFollowService.getFollowerList(userId, page, size));
    }

    @GetMapping("/status/{targetUserId}")
    public RespResult<Map<String, Object>> getFollowStatus(
            @PathVariable Long targetUserId,
            @RequestHeader("X-User-Id") Long userId) {
        Map<String, Object> result = new HashMap<>();
        result.put("isFollowing", userFollowService.isFollowing(userId, targetUserId));
        result.put("followingCount", userFollowService.getFollowingCount(targetUserId));
        result.put("followerCount", userFollowService.getFollowerCount(targetUserId));
        return RespResult.success(result);
    }
}
