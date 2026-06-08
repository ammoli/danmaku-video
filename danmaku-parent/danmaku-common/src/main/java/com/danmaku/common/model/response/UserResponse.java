package com.danmaku.common.model.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserResponse {

    private Long id;

    private String username;

    private String avatar;

    private String bio;

    private Integer role;

    private Integer creatorStatus;

    private Integer status;

    private LocalDateTime createTime;
}
