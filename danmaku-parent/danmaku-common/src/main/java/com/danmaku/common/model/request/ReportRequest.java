package com.danmaku.common.model.request;

import lombok.Data;

@Data
public class ReportRequest {

    private Integer targetType;

    private Long targetId;

    private String reason;

    private String category;
}
