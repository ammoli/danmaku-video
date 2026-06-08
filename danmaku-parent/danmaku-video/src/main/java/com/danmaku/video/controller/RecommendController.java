package com.danmaku.video.controller;

import com.danmaku.common.util.RespResult;
import com.danmaku.video.entity.Recommend;
import com.danmaku.video.service.RecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommend")
public class RecommendController {

    @Autowired
    private RecommendService recommendService;

    @GetMapping("/active")
    public RespResult<List<Recommend>> getActiveRecommends() {
        return RespResult.success(recommendService.getActiveRecommends());
    }
}
