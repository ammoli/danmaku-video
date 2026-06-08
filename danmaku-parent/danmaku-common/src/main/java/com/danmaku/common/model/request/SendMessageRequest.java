package com.danmaku.common.model.request;

import lombok.Data;

@Data
public class SendMessageRequest {

    private Long targetUserId;

    private String targetUsername;

    private String content;
}
