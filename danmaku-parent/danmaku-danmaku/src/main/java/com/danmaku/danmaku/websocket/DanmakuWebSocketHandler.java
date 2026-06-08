package com.danmaku.danmaku.websocket;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.danmaku.common.model.dto.DanmakuDTO;
import com.danmaku.common.model.request.SaveDanmakuRequest;
import com.danmaku.common.util.JwtUtil;
import com.danmaku.danmaku.config.RabbitMQConfig;
import com.danmaku.danmaku.entity.Danmaku;
import com.danmaku.danmaku.service.DanmakuService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ServerEndpoint("/ws/danmaku/{videoId}")
public class DanmakuWebSocketHandler {

    private static ApplicationContext applicationContext;

    private static WebSocketSessionManager sessionManager;

    private final Map<String, Long> onlineUsers = new ConcurrentHashMap<>();

    public static void setApplicationContext(ApplicationContext context) {
        applicationContext = context;
    }

    public static void setSessionManager(WebSocketSessionManager manager) {
        sessionManager = manager;
    }

    @OnOpen
    public void onOpen(Session session, @PathParam("videoId") Long videoId) {
        String token = getTokenFromSession(session);
        if (token == null || !JwtUtil.validateToken(token)) {
            sendError(session, "未登录或token已过期");
            try {
                session.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        Long userId = JwtUtil.getUserId(token);
        String username = JwtUtil.getUsername(token);

        sessionManager.addSession(videoId, session, userId);
        onlineUsers.put(session.getId(), userId);

        DanmakuService danmakuService = applicationContext.getBean(DanmakuService.class);
        List<DanmakuDTO> historyDanmaku = danmakuService.getDanmakuByVideoId(videoId);
        JSONObject historyMsg = new JSONObject();
        historyMsg.put("type", "HISTORY");
        historyMsg.put("data", historyDanmaku);
        sendMessage(session, historyMsg.toJSONString());

        JSONObject systemMsg = new JSONObject();
        systemMsg.put("type", "SYSTEM");
        systemMsg.put("message", username + "进入了直播间");
        sessionManager.broadcastToVideo(videoId, systemMsg.toJSONString());
    }

    @OnMessage
    public void onMessage(String message, Session session, @PathParam("videoId") Long videoId) {
        try {
            JSONObject json = JSON.parseObject(message);
            String type = json.getString("type");

            if ("SEND".equals(type)) {
                handleSendDanmaku(session, json, videoId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendError(session, "消息处理失败: " + e.getMessage());
        }
    }

    @OnClose
    public void onClose(Session session, @PathParam("videoId") Long videoId) {
        Long userId = onlineUsers.remove(session.getId());
        sessionManager.removeSession(videoId, session);

        if (userId != null) {
            JSONObject systemMsg = new JSONObject();
            systemMsg.put("type", "SYSTEM");
            systemMsg.put("message", "用户离开了直播间");
            sessionManager.broadcastToVideo(videoId, systemMsg.toJSONString());
        }
    }

    @OnError
    public void onError(Session session, Throwable error) {
        error.printStackTrace();
        System.out.println("WebSocket错误: " + error.getMessage());
    }

    private void handleSendDanmaku(Session session, JSONObject json, Long videoId) {
        Long userId = onlineUsers.get(session.getId());
        if (userId == null) {
            sendError(session, "用户未登录");
            return;
        }

        String content = json.getString("content");
        String color = json.getString("color");
        if (!StringUtils.hasText(color)) {
            color = "#FFFFFF";
        }
        Integer position = json.getInteger("position");
        if (position == null) {
            position = 1;
        }
        Float timePoint = json.getFloat("timePoint");
        if (timePoint == null) {
            timePoint = 0f;
        }

        if (!StringUtils.hasText(content) || content.length() > 200) {
            sendError(session, "弹幕内容不合法");
            return;
        }

        Danmaku danmaku = new Danmaku();
        danmaku.setVideoId(videoId);
        danmaku.setUserId(userId);
        danmaku.setContent(content);
        danmaku.setColor(color);
        danmaku.setPosition(position);
        danmaku.setTimePoint(new java.math.BigDecimal(timePoint.toString()));
        danmaku.setCreateTime(java.time.LocalDateTime.now());

        // 发送到RabbitMQ队列进行异步处理
        RabbitTemplate rabbitTemplate = applicationContext.getBean(RabbitTemplate.class);
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.DANMAKU_EXCHANGE,
            RabbitMQConfig.DANMAKU_ROUTING_KEY,
            JSON.toJSONString(danmaku)
        );

        // 立即返回ACK给客户端
        JSONObject ackMsg = new JSONObject();
        ackMsg.put("type", "ACK");
        ackMsg.put("message", "弹幕已提交");
        sendMessage(session, ackMsg.toJSONString());
    }

    public void broadcastToVideo(Long videoId, String message) {
        sessionManager.broadcastToVideo(videoId, message);
    }

    private String getTokenFromSession(Session session) {
        Map<String, List<String>> params = session.getRequestParameterMap();
        List<String> tokenList = params.get("token");
        if (tokenList != null && !tokenList.isEmpty()) {
            return tokenList.get(0);
        }
        return null;
    }

    private void sendMessage(Session session, String message) {
        if (session.isOpen()) {
            try {
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void sendError(Session session, String errorMessage) {
        JSONObject errorMsg = new JSONObject();
        errorMsg.put("type", "ERROR");
        errorMsg.put("message", errorMessage);
        sendMessage(session, errorMsg.toJSONString());
    }
}
