package com.danmaku.common.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

@Data
public class SaveDanmakuRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "视频ID不能为空")
    private Long videoId;

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotBlank(message = "弹幕内容不能为空")
    @Size(max = 200, message = "弹幕内容不能超过200个字符")
    private String content;

    private String color = "#FFFFFF";

    private Integer position = 1;

    private Float timePoint = 0f;
}
