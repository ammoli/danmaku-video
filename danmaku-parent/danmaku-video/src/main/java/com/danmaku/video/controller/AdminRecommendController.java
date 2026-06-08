package com.danmaku.video.controller;

import com.danmaku.common.util.RespResult;
import com.danmaku.video.entity.Recommend;
import com.danmaku.video.service.RecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/recommend")
public class AdminRecommendController {

    @Autowired
    private RecommendService recommendService;

    @GetMapping("/list")
    public RespResult<List<Recommend>> getRecommendList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return RespResult.success(recommendService.getRecommendList(page, size));
    }

    @PostMapping
    public RespResult<Recommend> addRecommend(@RequestBody Recommend recommend) {
        return RespResult.success(recommendService.addRecommend(recommend));
    }

    @DeleteMapping("/{id}")
    public RespResult<Void> removeRecommend(@PathVariable Long id) {
        recommendService.removeRecommend(id);
        return RespResult.success();
    }
}
