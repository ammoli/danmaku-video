package com.danmaku.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.danmaku.common.exception.BusinessException;
import com.danmaku.user.entity.CreatorApplication;
import com.danmaku.user.entity.User;
import com.danmaku.user.mapper.CreatorApplicationMapper;
import com.danmaku.user.mapper.UserMapper;
import com.danmaku.user.service.CreatorApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CreatorApplicationServiceImpl implements CreatorApplicationService {

    @Autowired
    private CreatorApplicationMapper applicationMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public void applyCreator(Long userId, String realName, String idCard) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        CreatorApplication application = new CreatorApplication();
        application.setUserId(userId);
        application.setRealName(realName);
        application.setIdCard(idCard);
        application.setStatus(0);
        application.setCreateTime(LocalDateTime.now());
        applicationMapper.insert(application);
    }

    @Override
    public Page<CreatorApplication> getApplicationList(Integer status, Integer page, Integer size) {
        Page<CreatorApplication> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<CreatorApplication> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(CreatorApplication::getStatus, status);
        }
        wrapper.orderByDesc(CreatorApplication::getCreateTime);
        return applicationMapper.selectPage(pageInfo, wrapper);
    }

    @Override
    @Transactional
    public void reviewApplication(Long applicationId, Long reviewerId, Integer status, String comment) {
        CreatorApplication application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException(404, "申请记录不存在");
        }

        application.setReviewerId(reviewerId);
        application.setStatus(status);
        application.setReviewComment(comment);
        application.setReviewTime(LocalDateTime.now());
        applicationMapper.updateById(application);

        if (status == 1) {
            User user = userMapper.selectById(application.getUserId());
            if (user != null) {
                user.setCreatorStatus(2);
                userMapper.updateById(user);
            }
        } else if (status == 2) {
            User user = userMapper.selectById(application.getUserId());
            if (user != null) {
                user.setCreatorStatus(0);
                userMapper.updateById(user);
            }
        }
    }
}
