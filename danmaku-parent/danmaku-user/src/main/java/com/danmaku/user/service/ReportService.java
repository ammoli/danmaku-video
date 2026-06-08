package com.danmaku.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.danmaku.user.entity.Report;

public interface ReportService {

    void submitReport(Long reporterId, Integer targetType, Long targetId, String reason, String category);

    Page<Report> getReportList(Integer status, Integer page, Integer size);

    void handleReport(Long reportId, Long handlerId, Integer status, String result);
}
