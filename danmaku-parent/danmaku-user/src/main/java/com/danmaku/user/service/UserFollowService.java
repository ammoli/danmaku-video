package com.danmaku.user.service;

import com.danmaku.common.model.response.UserResponse;

import java.util.List;

public interface UserFollowService {

    void followUser(Long userId, Long targetUserId);

    void unfollowUser(Long userId, Long targetUserId);

    List<UserResponse> getFollowingList(Long userId, Integer page, Integer size);

    List<UserResponse> getFollowerList(Long userId, Integer page, Integer size);

    boolean isFollowing(Long userId, Long targetUserId);

    Long getFollowingCount(Long userId);

    Long getFollowerCount(Long userId);
}
