package com.danmaku.user.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.danmaku.common.constant.AuthConstants;
import com.danmaku.common.exception.BusinessException;
import com.danmaku.common.util.RespResult;
import com.danmaku.user.entity.CreatorApplication;
import com.danmaku.user.service.CreatorApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/creator")
public class AdminCreatorController {

    @Autowired
    private CreatorApplicationService creatorApplicationService;

    @GetMapping("/list")
    public RespResult<Page<CreatorApplication>> getApplicationList(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return RespResult.success(creatorApplicationService.getApplicationList(status, page, size));
    }

    @PutMapping("/{id}/review")
    public RespResult<Void> reviewApplication(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long reviewerId,
            @RequestHeader("X-Role") Integer role,
            @RequestBody Map<String, Object> requestBody) {
        checkAdminRole(role);
        Integer status = (Integer) requestBody.get("status");
        String comment = (String) requestBody.get("reviewComment");
        creatorApplicationService.reviewApplication(id, reviewerId, status, comment);
        return RespResult.success();
    }

    private void checkAdminRole(Integer role) {
        if (role == null || role != AuthConstants.ROLE_ADMIN) {
            throw new BusinessException(403, "无权限访问");
        }
    }
}
