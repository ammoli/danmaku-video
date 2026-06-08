package com.danmaku.common.model.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PrivateMessageDTO {

    private Long id;

    private Long senderId;

    private Long receiverId;

    private String content;

    private Integer isRead;

    private LocalDateTime createTime;

    private String username;

    private String avatar;

    private Boolean isMine;
}
