package com.example.fusionsystem.common;

import cn.hutool.json.JSONObject;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@ServerEndpoint(value = "/chatServer/{userId}")
@Component
public class WebSocketServer {

    /** userId -> 该用户的所有连接（聊天页 + 通知通道 可能同时存在） */
    private static final Map<Integer, Set<Session>> SESSION_MAP = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") Integer userId) {
        SESSION_MAP.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(session);
        log.info("用户加入 userId={}, 该用户连接数={}, 在线用户数={}",
                userId, SESSION_MAP.get(userId).size(), SESSION_MAP.size());
    }

    @OnClose
    public void onClose(Session session, @PathParam("userId") Integer userId) {
        Set<Session> sessions = SESSION_MAP.get(userId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                SESSION_MAP.remove(userId, sessions);
            }
        }
        log.info("用户退出 userId={}", userId);
    }

    @OnMessage
    public void onMessage(Session session, String message, @PathParam("userId") Integer userId) {
        try {
            JSONObject object = new JSONObject(message);
            Integer toUserId = object.getInt("toUserId");
            if (toUserId == null) {
                return;
            }
            // 发送人以服务端会话为准，防止前端伪造
            object.set("fromUserId", userId);
            sendToUser(toUserId, object.toString());
        } catch (Exception e) {
            log.error("处理客户端消息失败 userId={}", userId, e);
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        log.error("WebSocket 异常: {}", throwable.getMessage());
    }

    /**
     * 给指定用户的所有连接推送文本，返回是否至少送达一个在线连接。
     * 静态方法：@ServerEndpoint 的实例由容器创建，拿不到 Spring 注入的 Bean。
     */
    public static boolean sendToUser(Integer userId, String message) {
        if (userId == null || message == null) {
            return false;
        }
        Set<Session> sessions = SESSION_MAP.get(userId);
        if (sessions == null || sessions.isEmpty()) {
            return false;
        }

        boolean sent = false;
        for (Session s : sessions) {
            if (s == null || !s.isOpen()) {
                continue;
            }
            try {
                synchronized (s) {
                    s.getBasicRemote().sendText(message);
                }
                sent = true;
            } catch (Exception e) {
                log.warn("推送失败 userId={}, sessionId={}", userId, s.getId());
            }
        }
        return sent;
    }

    public static boolean isOnline(Integer userId) {
        Set<Session> sessions = SESSION_MAP.get(userId);
        return sessions != null && sessions.stream().anyMatch(Session::isOpen);
    }
}
