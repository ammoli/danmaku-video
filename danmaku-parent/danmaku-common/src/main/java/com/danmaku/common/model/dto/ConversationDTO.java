package com.danmaku.common.model.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ConversationDTO {

    private Long id;

    private Long userId;

    private String username;

    private String avatar;

    private String lastMessage;

    private LocalDateTime lastTime;

    private Integer unreadCount;
}
