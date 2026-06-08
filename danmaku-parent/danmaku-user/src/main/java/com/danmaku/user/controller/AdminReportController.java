package com.danmaku.user.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.danmaku.common.util.RespResult;
import com.danmaku.user.entity.Report;
import com.danmaku.user.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/report")
public class AdminReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/list")
    public RespResult<Page<Report>> getReportList(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return RespResult.success(reportService.getReportList(status, page, size));
    }

    @PutMapping("/{id}/handle")
    public RespResult<Void> handleReport(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long handlerId,
            @RequestBody Map<String, Object> params) {
        Integer status = (Integer) params.get("status");
        String result = (String) params.get("handleResult");
        reportService.handleReport(id, handlerId, status, result);
        return RespResult.success();
    }
}
