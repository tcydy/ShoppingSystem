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

/**
 * 聊天/通知的长连接。
 *
 * 连接地址：ws://host/chatServer/{role}/{userId}
 * role：0-买家 1-商家 2-管理员（与 chat.from_user_role 一致）
 *
 * 为什么地址里必须带 role：userId 在三张账号表里各自自增，
 * 买家 id=1 与商家 id=1 是两个人。只用 userId 做 key 会让他们的消息串到一起。
 */
@Slf4j
@ServerEndpoint(value = "/chatServer/{role}/{userId}")
@Component
public class WebSocketServer {

    /** "role:userId" -> 该身份的所有连接（聊天页 + 通知通道 可能同时存在） */
    private static final Map<String, Set<Session>> SESSION_MAP = new ConcurrentHashMap<>();

    private static String key(Integer role, Integer userId) {
        return (role == null ? 0 : role) + ":" + userId;
    }

    @OnOpen
    public void onOpen(Session session, @PathParam("role") Integer role, @PathParam("userId") Integer userId) {
        String key = key(role, userId);
        SESSION_MAP.computeIfAbsent(key, k -> ConcurrentHashMap.newKeySet()).add(session);
        log.info("用户加入 key={}, 该身份连接数={}, 在线身份数={}",
                key, SESSION_MAP.get(key).size(), SESSION_MAP.size());
    }

    @OnClose
    public void onClose(Session session, @PathParam("role") Integer role, @PathParam("userId") Integer userId) {
        String key = key(role, userId);
        Set<Session> sessions = SESSION_MAP.get(key);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                SESSION_MAP.remove(key, sessions);
            }
        }
        log.info("用户退出 key={}", key);
    }

    @OnMessage
    public void onMessage(Session session, String message,
            @PathParam("role") Integer role, @PathParam("userId") Integer userId) {
        try {
            JSONObject object = new JSONObject(message);
            Integer toUserId = object.getInt("toUserId");
            Integer toRole = object.getInt("toRole");
            if (toUserId == null) {
                log.warn("消息缺少 toUserId, key={}", key(role, userId));
                return;
            }
            if (toRole == null) {
                // 没有接收方身份就无法定位收件人，直接丢弃，避免发错人
                log.warn("消息缺少 toRole，已丢弃, key={}, toUserId={}", key(role, userId), toUserId);
                return;
            }
            // 发送人以服务端会话为准，防止前端伪造
            object.set("fromUserId", userId);
            object.set("fromUserRole", role);
            object.set("toUserId", toUserId);
            object.set("toUserRole", toRole);
            sendToUser(toRole, toUserId, object.toString());
        } catch (Exception e) {
            log.error("处理客户端消息失败 key={}", key(role, userId), e);
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        log.error("WebSocket 异常: {}", throwable.getMessage());
    }

    /**
     * 给某个身份的所有连接推送文本，返回是否至少送达一个在线连接。
     * 静态方法：@ServerEndpoint 的实例由容器创建，拿不到 Spring 注入的 Bean。
     */
    public static boolean sendToUser(Integer role, Integer userId, String message) {
        if (userId == null || message == null) {
            return false;
        }
        Set<Session> sessions = SESSION_MAP.get(key(role, userId));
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
                log.warn("推送失败 key={}, sessionId={}", key(role, userId), s.getId());
            }
        }
        return sent;
    }

    public static boolean isOnline(Integer role, Integer userId) {
        Set<Session> sessions = SESSION_MAP.get(key(role, userId));
        return sessions != null && sessions.stream().anyMatch(Session::isOpen);
    }

    /** 历史兼容：只按 userId 判断在线时按买家身份处理 */
    public static boolean isOnline(Integer userId) {
        return isOnline(0, userId);
    }
}
