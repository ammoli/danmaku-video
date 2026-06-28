package com.danmaku.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.danmaku.common.constant.ResultCode;
import com.danmaku.common.exception.BusinessException;
import com.danmaku.common.model.response.UserResponse;
import com.danmaku.user.entity.User;
import com.danmaku.user.entity.UserFollow;
import com.danmaku.user.mapper.UserFollowMapper;
import com.danmaku.user.mapper.UserMapper;
import com.danmaku.user.service.UserFollowService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class UserFollowServiceImpl implements UserFollowService {

    @Autowired
    private UserFollowMapper userFollowMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public void followUser(Long userId, Long targetUserId) {
        if (userId.equals(targetUserId)) {
            throw new BusinessException(ResultCode.FOLLOW_SELF.getCode(), ResultCode.FOLLOW_SELF.getMessage());
        }

        User targetUser = userMapper.selectById(targetUserId);
        if (targetUser == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "目标用户不存在");
        }

        LambdaQueryWrapper<UserFollow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFollow::getFollowerId, userId)
               .eq(UserFollow::getFollowingId, targetUserId);

        if (userFollowMapper.exists(wrapper)) {
            throw new BusinessException(ResultCode.ALREADY_FOLLOWED.getCode(), ResultCode.ALREADY_FOLLOWED.getMessage());
        }

        UserFollow userFollow = new UserFollow();
        userFollow.setFollowerId(userId);
        userFollow.setFollowingId(targetUserId);
        userFollow.setCreateTime(LocalDateTime.now());
        userFollowMapper.insert(userFollow);
    }

    @Override
    public void unfollowUser(Long userId, Long targetUserId) {
        LambdaQueryWrapper<UserFollow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFollow::getFollowerId, userId)
               .eq(UserFollow::getFollowingId, targetUserId);

        UserFollow userFollow = userFollowMapper.selectOne(wrapper);
        if (userFollow == null) {
            throw new BusinessException(ResultCode.NOT_FOLLOWED_YET.getCode(), ResultCode.NOT_FOLLOWED_YET.getMessage());
        }

        userFollowMapper.deleteById(userFollow.getId());
    }

    @Override
    public List<UserResponse> getFollowingList(Long userId, Integer page, Integer size) {
        Page<UserFollow> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<UserFollow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFollow::getFollowerId, userId)
               .orderByDesc(UserFollow::getCreateTime);

        Page<UserFollow> result = userFollowMapper.selectPage(pageInfo, wrapper);
        List<UserResponse> userList = new ArrayList<>();

        for (UserFollow follow : result.getRecords()) {
            User user = userMapper.selectById(follow.getFollowingId());
            if (user != null) {
                UserResponse response = new UserResponse();
                BeanUtils.copyProperties(user, response);
                userList.add(response);
            }
        }

        return userList;
    }

    @Override
    public List<UserResponse> getFollowerList(Long userId, Integer page, Integer size) {
        Page<UserFollow> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<UserFollow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFollow::getFollowingId, userId)
               .orderByDesc(UserFollow::getCreateTime);

        Page<UserFollow> result = userFollowMapper.selectPage(pageInfo, wrapper);
        List<UserResponse> userList = new ArrayList<>();

        for (UserFollow follow : result.getRecords()) {
            User user = userMapper.selectById(follow.getFollowerId());
            if (user != null) {
                UserResponse response = new UserResponse();
                BeanUtils.copyProperties(user, response);
                userList.add(response);
            }
        }

        return userList;
    }

    @Override
    public boolean isFollowing(Long userId, Long targetUserId) {
        LambdaQueryWrapper<UserFollow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFollow::getFollowerId, userId)
               .eq(UserFollow::getFollowingId, targetUserId);
        return userFollowMapper.exists(wrapper);
    }

    @Override
    public Long getFollowingCount(Long userId) {
        LambdaQueryWrapper<UserFollow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFollow::getFollowerId, userId);
        return userFollowMapper.selectCount(wrapper);
    }

    @Override
    public Long getFollowerCount(Long userId) {
        LambdaQueryWrapper<UserFollow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFollow::getFollowingId, userId);
        return userFollowMapper.selectCount(wrapper);
    }
}
