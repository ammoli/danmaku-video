package com.danmaku.common.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminLoginResponse {

    private String token;

    private AdminInfo admin;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AdminInfo {
        private Long id;
        private String username;
        private String avatar;
    }
}
