package com.danmaku.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.danmaku.common.exception.BusinessException;
import com.danmaku.user.entity.Report;
import com.danmaku.user.mapper.ReportMapper;
import com.danmaku.user.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private ReportMapper reportMapper;

    @Override
    public void submitReport(Long reporterId, Integer targetType, Long targetId, String reason, String category) {
        Report report = new Report();
        report.setReporterId(reporterId);
        report.setTargetType(targetType);
        report.setTargetId(targetId);
        report.setReason(reason);
        report.setCategory(category);
        report.setStatus(0);
        report.setCreateTime(LocalDateTime.now());
        reportMapper.insert(report);
    }

    @Override
    public Page<Report> getReportList(Integer status, Integer page, Integer size) {
        Page<Report> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Report::getStatus, status);
        }
        wrapper.orderByDesc(Report::getCreateTime);
        return reportMapper.selectPage(pageInfo, wrapper);
    }

    @Override
    public void handleReport(Long reportId, Long handlerId, Integer status, String result) {
        Report report = reportMapper.selectById(reportId);
        if (report == null) {
            throw new BusinessException(404, "举报记录不存在");
        }
        if (report.getStatus() != 0) {
            throw new BusinessException(400, "该举报已处理");
        }
        report.setHandlerId(handlerId);
        report.setStatus(status);
        report.setHandleResult(result);
        report.setHandleTime(LocalDateTime.now());
        reportMapper.updateById(report);
    }
}
