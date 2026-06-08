package com.danmaku.danmaku.controller;

import com.danmaku.common.model.dto.DanmakuDTO;
import com.danmaku.common.model.request.SaveDanmakuRequest;
import com.danmaku.common.util.RespResult;
import com.danmaku.danmaku.service.DanmakuService;
import com.danmaku.danmaku.websocket.DanmakuWebSocketHandler;
import com.alibaba.fastjson2.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/danmaku")
public class DanmakuController {

    @Autowired
    private DanmakuService danmakuService;

    @GetMapping("/video/{videoId}")
    public RespResult<List<DanmakuDTO>> getDanmakuByVideoId(@PathVariable Long videoId) {
        return RespResult.success(danmakuService.getDanmakuByVideoId(videoId));
    }

    @GetMapping("/video/{videoId}/range")
    public RespResult<List<DanmakuDTO>> getDanmakuByTimeRange(
            @PathVariable Long videoId,
            @RequestParam Float startTime,
            @RequestParam Float endTime) {
        return RespResult.success(danmakuService.getDanmakuByTimeRange(videoId, startTime, endTime));
    }

    @Autowired
    private DanmakuWebSocketHandler webSocketHandler;

    @PostMapping
    public RespResult<DanmakuDTO> sendDanmaku(@RequestBody SaveDanmakuRequest request,
                                               @RequestHeader("X-User-Id") Long userId) {
        request.setUserId(userId);
        DanmakuDTO danmaku = danmakuService.saveDanmaku(request);

        JSONObject broadcastMsg = new JSONObject();
        broadcastMsg.put("type", "RECEIVE");
        broadcastMsg.put("data", danmaku);
        webSocketHandler.broadcastToVideo(request.getVideoId(), broadcastMsg.toJSONString());

        return RespResult.success(danmaku);
    }

    @DeleteMapping("/{id}")
    public RespResult<Void> deleteDanmaku(@PathVariable Long id,
                                          @RequestHeader("X-User-Id") Long userId) {
        danmakuService.deleteDanmaku(id, userId);
        return RespResult.success();
    }

    @GetMapping("/my")
    public RespResult<List<DanmakuDTO>> getMyDanmaku(@RequestHeader("X-User-Id") Long userId,
                                                      @RequestParam(defaultValue = "1") Integer page,
                                                      @RequestParam(defaultValue = "20") Integer size) {
        return RespResult.success(danmakuService.getDanmakuByUserId(userId, page, size));
    }
}
