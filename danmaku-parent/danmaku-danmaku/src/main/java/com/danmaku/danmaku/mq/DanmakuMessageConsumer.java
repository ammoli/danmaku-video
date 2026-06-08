package com.danmaku.danmaku.mq;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.danmaku.common.model.dto.DanmakuDTO;
import com.danmaku.common.model.request.SaveDanmakuRequest;
import com.danmaku.danmaku.config.RabbitMQConfig;
import com.danmaku.danmaku.entity.Danmaku;
import com.danmaku.danmaku.service.DanmakuService;
import com.danmaku.danmaku.websocket.DanmakuWebSocketHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DanmakuMessageConsumer {

    @Autowired
    private DanmakuService danmakuService;

    @Autowired
    private DanmakuWebSocketHandler webSocketHandler;

    @RabbitListener(queues = RabbitMQConfig.DANMAKU_QUEUE)
    public void handleDanmakuMessage(String message) {
        try {
            Danmaku danmaku = JSON.parseObject(message, Danmaku.class);

            SaveDanmakuRequest request = new SaveDanmakuRequest();
            request.setVideoId(danmaku.getVideoId());
            request.setUserId(danmaku.getUserId());
            request.setContent(danmaku.getContent());
            request.setColor(danmaku.getColor());
            request.setPosition(danmaku.getPosition());
            request.setTimePoint(danmaku.getTimePoint().floatValue());

            DanmakuDTO savedDanmaku = danmakuService.saveDanmaku(request);

            JSONObject broadcastMsg = new JSONObject();
            broadcastMsg.put("type", "RECEIVE");
            broadcastMsg.put("data", savedDanmaku);
            webSocketHandler.broadcastToVideo(danmaku.getVideoId(), broadcastMsg.toJSONString());

        } catch (Exception e) {
            System.err.println("处理弹幕消息失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
