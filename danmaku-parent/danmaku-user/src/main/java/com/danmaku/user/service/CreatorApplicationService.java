package com.danmaku.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.danmaku.user.entity.CreatorApplication;

import java.util.List;

public interface CreatorApplicationService {

    void applyCreator(Long userId, String realName, String idCard);

    Page<CreatorApplication> getApplicationList(Integer status, Integer page, Integer size);

    void reviewApplication(Long applicationId, Long reviewerId, Integer status, String comment);
}
