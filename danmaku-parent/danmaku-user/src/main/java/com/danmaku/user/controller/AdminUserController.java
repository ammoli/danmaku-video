package com.danmaku.user.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.danmaku.common.constant.AuthConstants;
import com.danmaku.common.exception.BusinessException;
import com.danmaku.common.model.response.UserResponse;
import com.danmaku.common.util.RespResult;
import com.danmaku.user.entity.User;
import com.danmaku.user.mapper.UserMapper;
import com.danmaku.user.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/user")
public class AdminUserController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserService userService;

    @GetMapping("/list")
    public RespResult<Page<UserResponse>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer role,
            @RequestParam(required = false) Integer status) {
        Page<User> pageInfo = new Page<>(page, size);
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>();
        if (role != null) {
            wrapper.eq(User::getRole, role);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreateTime);
        Page<User> result = userMapper.selectPage(pageInfo, wrapper);

        Page<UserResponse> responsePage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        responsePage.setRecords(result.getRecords().stream()
                .map(this::convertToResponse)
                .toList());
        return RespResult.success(responsePage);
    }

    @GetMapping("/{id}")
    public RespResult<UserResponse> getUserById(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return RespResult.success(convertToResponse(user));
    }

    @PutMapping("/{id}/status")
    public RespResult<Void> updateUserStatus(
            @PathVariable Long id,
            @RequestParam Integer status,
            @RequestHeader("X-Role") Integer role) {
        checkAdminRole(role);
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        return RespResult.success();
    }

    @DeleteMapping("/{id}")
    public RespResult<Void> deleteUser(
            @PathVariable Long id,
            @RequestHeader("X-Role") Integer role) {
        checkAdminRole(role);
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if (user.getRole() == AuthConstants.ROLE_ADMIN) {
            throw new BusinessException(400, "不能删除管理员账号");
        }
        userMapper.deleteById(id);
        return RespResult.success();
    }

    private void checkAdminRole(Integer role) {
        if (role == null || role != AuthConstants.ROLE_ADMIN) {
            throw new BusinessException(403, "无权限访问");
        }
    }

    private UserResponse convertToResponse(User user) {
        UserResponse response = new UserResponse();
        BeanUtils.copyProperties(user, response);
        return response;
    }
}