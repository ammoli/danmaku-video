package com.danmaku.danmaku.websocket;

import org.springframework.stereotype.Component;

import jakarta.websocket.Session;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WebSocketSessionManager {

    private final Map<Long, Set<Session>> videoSessions = new ConcurrentHashMap<>();

    private final Map<String, Session> sessionMap = new ConcurrentHashMap<>();

    private final Map<String, Long> sessionUserMap = new ConcurrentHashMap<>();

    public void addSession(Long videoId, Session session, Long userId) {
        videoSessions.computeIfAbsent(videoId, k -> ConcurrentHashMap.newKeySet()).add(session);
        sessionMap.put(session.getId(), session);
        sessionUserMap.put(session.getId(), userId);
    }

    public void removeSession(Long videoId, Session session) {
        if (videoSessions.containsKey(videoId)) {
            videoSessions.get(videoId).remove(session);
            if (videoSessions.get(videoId).isEmpty()) {
                videoSessions.remove(videoId);
            }
        }
        sessionMap.remove(session.getId());
        sessionUserMap.remove(session.getId());
    }

    public void broadcastToVideo(Long videoId, String message) {
        Set<Session> sessions = videoSessions.get(videoId);
        if (sessions != null && !sessions.isEmpty()) {
            for (Session session : sessions) {
                if (session.isOpen()) {
                    try {
                        session.getBasicRemote().sendText(message);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    public Long getUserIdBySession(String sessionId) {
        return sessionUserMap.get(sessionId);
    }

    public Session getSessionById(String sessionId) {
        return sessionMap.get(sessionId);
    }

    public int getOnlineCount(Long videoId) {
        Set<Session> sessions = videoSessions.get(videoId);
        return sessions != null ? sessions.size() : 0;
    }
}
