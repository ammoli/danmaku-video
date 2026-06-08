package com.danmaku.danmaku.config;

import com.danmaku.danmaku.websocket.DanmakuWebSocketHandler;
import com.danmaku.danmaku.websocket.WebSocketSessionManager;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;
import org.springframework.context.annotation.Bean;
@Configuration
@EnableWebSocket
public class WebSocketConfig {

    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private WebSocketSessionManager sessionManager;

    @PostConstruct
    public void init() {
        DanmakuWebSocketHandler.setApplicationContext(applicationContext);
        DanmakuWebSocketHandler.setSessionManager(sessionManager);
    }
}
