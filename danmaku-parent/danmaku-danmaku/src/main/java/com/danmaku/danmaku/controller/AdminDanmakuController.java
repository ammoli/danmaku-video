package com.danmaku.danmaku.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.danmaku.common.constant.AuthConstants;
import com.danmaku.common.exception.BusinessException;
import com.danmaku.common.model.dto.DanmakuDTO;
import com.danmaku.common.util.RespResult;
import com.danmaku.danmaku.entity.Danmaku;
import com.danmaku.danmaku.mapper.DanmakuMapper;
import com.danmaku.danmaku.service.DanmakuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/danmaku")
public class AdminDanmakuController {

    @Autowired
    private DanmakuService danmakuService;

    @Autowired
    private DanmakuMapper danmakuMapper;

    @GetMapping("/list")
    public RespResult<Page<DanmakuDTO>> getDanmakuList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long videoId,
            @RequestParam(required = false) String content,
            @RequestHeader("X-Role") Integer role) {
        checkAdminRole(role);
        Page<DanmakuDTO> result = danmakuService.getDanmakuListForAdmin(videoId, content, page, size);
        return RespResult.success(result);
    }

    @GetMapping("/video/{videoId}")
    public RespResult<List<DanmakuDTO>> getDanmakuByVideoId(
            @PathVariable Long videoId,
            @RequestHeader("X-Role") Integer role) {
        checkAdminRole(role);
        return RespResult.success(danmakuService.getDanmakuByVideoId(videoId));
    }

    @DeleteMapping("/{id}")
    public RespResult<Void> deleteDanmaku(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader("X-Role") Integer role) {
        danmakuService.deleteDanmaku(id, userId, role);
        return RespResult.success();
    }

    private void checkAdminRole(Integer role) {
        if (role == null || role != AuthConstants.ROLE_ADMIN) {
            throw new BusinessException(403, "无权限访问");
        }
    }
}
