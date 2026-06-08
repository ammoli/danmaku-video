package com.danmaku.user.controller;

import com.danmaku.common.model.request.ReportRequest;
import com.danmaku.common.util.RespResult;
import com.danmaku.user.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/report")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @PostMapping
    public RespResult<Void> submitReport(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody ReportRequest request) {
        reportService.submitReport(userId, request.getTargetType(), request.getTargetId(), request.getReason(), request.getCategory());
        return RespResult.success();
    }
}
