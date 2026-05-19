package com.campus.runner.common.websocket;

import cn.hutool.core.util.StrUtil;
import com.campus.runner.common.utils.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import jakarta.websocket.server.ServerEndpointConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
@ServerEndpoint(value = "/ws-raw", configurator = ChatWebSocketHandler.SpringConfigurator.class)
public class ChatWebSocketHandler {

    private static JwtUtils jwtUtils;
    private static ObjectMapper objectMapper;

    @Autowired
    public void setJwtUtils(JwtUtils jwtUtils) {
        ChatWebSocketHandler.jwtUtils = jwtUtils;
    }

    @Autowired
    public void setObjectMapper(ObjectMapper objectMapper) {
        ChatWebSocketHandler.objectMapper = objectMapper;
    }

    // 用户ID -> WebSocketSession 映射
    private static final Map<Long, Session> userSessions = new ConcurrentHashMap<>();
    // SessionID -> 用户ID 映射
    private static final Map<String, Long> sessionUserMap = new ConcurrentHashMap<>();
    // 用户订阅的会话列表
    private static final Map<Long, Set<Long>> userSubscriptions = new ConcurrentHashMap<>();

    public static class SpringConfigurator extends ServerEndpointConfig.Configurator {
        @Override
        public <T> T getEndpointInstance(Class<T> clazz) {
            return clazz.cast(new ChatWebSocketHandler());
        }
    }

    @OnOpen
    public void onOpen(Session session, @PathParam("token") String token) throws IOException {
        if (token == null || token.isEmpty()) {
            // token可能不在path中，而是在query string中
            String query = session.getRequestURI().getQuery();
            if (query != null && query.contains("token=")) {
                token = query.substring(query.indexOf("token=") + 6);
            }
        }

        Long userId = getUserIdFromToken(token);
        if (userId == null) {
            try {
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "无效token"));
            } catch (IOException e) {
                // ignore
            }
            return;
        }

        userSessions.put(userId, session);
        sessionUserMap.put(session.getId(), userId);
        userSubscriptions.put(userId, new CopyOnWriteArraySet<>());

        sendMessage(session, "CONNECTED", "连接成功", null);
    }

    @OnMessage
    public void onMessage(String payload, Session session) throws IOException {
        Long userId = sessionUserMap.get(session.getId());
        if (userId == null) {
            return;
        }

        if (StrUtil.isBlank(payload)) {
            return;
        }

        WebSocketMessage wsMessage;
        try {
            wsMessage = objectMapper.readValue(payload, WebSocketMessage.class);
        } catch (Exception e) {
            sendMessage(session, "ERROR", "消息格式错误", null);
            return;
        }

        switch (wsMessage.getType()) {
            case "SUBSCRIBE_SESSION":
                handleSubscribeSession(userId, wsMessage.getSessionId());
                break;
            case "UNSUBSCRIBE_SESSION":
                handleUnsubscribeSession(userId, wsMessage.getSessionId());
                break;
            case "CHAT_MESSAGE":
                handleChatMessage(userId, wsMessage);
                break;
            case "PING":
                sendMessage(session, "PONG", "pong", null);
                break;
            default:
                sendMessage(session, "ERROR", "未知消息类型", null);
        }
    }

    @OnClose
    public void onClose(Session session) {
        Long userId = sessionUserMap.remove(session.getId());
        if (userId != null) {
            userSessions.remove(userId);
            userSubscriptions.remove(userId);
        }
    }

    @OnError
    public void onError(Session session, Throwable error) {
        onClose(session);
    }

    private void handleSubscribeSession(Long userId, Long chatSessionId) throws IOException {
        if (chatSessionId == null) {
            return;
        }
        Set<Long> subscriptions = userSubscriptions.get(userId);
        if (subscriptions != null) {
            subscriptions.add(chatSessionId);
        }
        Session session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            sendMessage(session, "SUBSCRIBED", "已订阅会话:" + chatSessionId, chatSessionId);
        }
    }

    private void handleUnsubscribeSession(Long userId, Long chatSessionId) {
        if (chatSessionId == null) {
            return;
        }
        Set<Long> subscriptions = userSubscriptions.get(userId);
        if (subscriptions != null) {
            subscriptions.remove(chatSessionId);
        }
    }

    private void handleChatMessage(Long senderId, WebSocketMessage wsMessage) {
        Long chatSessionId = wsMessage.getSessionId();
        if (chatSessionId == null) {
            return;
        }

        for (Map.Entry<Long, Set<Long>> entry : userSubscriptions.entrySet()) {
            Long userId = entry.getKey();
            Set<Long> sessions = entry.getValue();

            if (sessions.contains(chatSessionId)) {
                Session targetSession = userSessions.get(userId);
                if (targetSession != null && targetSession.isOpen()) {
                    try {
                        ChatMessageContent content = new ChatMessageContent();
                        content.setSessionId(chatSessionId);
                        content.setSenderId(senderId);
                        content.setContent(wsMessage.getContent());
                        content.setType(wsMessage.getMessageType());

                        sendMessage(targetSession, "MESSAGE", "新消息", content);
                    } catch (IOException e) {
                        // 忽略发送失败
                    }
                }
            }
        }
    }

    public static void broadcastToSession(Long chatSessionId, Object data) throws IOException {
        for (Map.Entry<Long, Set<Long>> entry : userSubscriptions.entrySet()) {
            if (entry.getValue().contains(chatSessionId)) {
                Session session = userSessions.get(entry.getKey());
                if (session != null && session.isOpen()) {
                    try {
                        sendMessage(session, "MESSAGE", "新消息", data);
                    } catch (IOException e) {
                        // 忽略
                    }
                }
            }
        }
    }

    public static void sendToUser(Long userId, String type, String info, Object data) {
        Session session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                sendMessage(session, type, info, data);
            } catch (IOException e) {
                // 忽略
            }
        }
    }

    private static void sendMessage(Session session, String type, String info, Object data) throws IOException {
        WebSocketMessage response = new WebSocketMessage();
        response.setType(type);
        response.setInfo(info);
        response.setData(data);
        session.getBasicRemote().sendText(objectMapper.writeValueAsString(response));
    }

    private Long getUserIdFromToken(String token) {
        if (StrUtil.isBlank(token)) {
            return null;
        }
        try {
            if (jwtUtils.validateToken(token)) {
                return jwtUtils.getUserId(token);
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    public static class WebSocketMessage {
        private String type;
        private String info;
        private Long sessionId;
        private String content;
        private Integer messageType;
        private Object data;

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getInfo() { return info; }
        public void setInfo(String info) { this.info = info; }
        public Long getSessionId() { return sessionId; }
        public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public Integer getMessageType() { return messageType; }
        public void setMessageType(Integer messageType) { this.messageType = messageType; }
        public Object getData() { return data; }
        public void setData(Object data) { this.data = data; }
    }

    public static class ChatMessageContent {
        private Long sessionId;
        private Long senderId;
        private String content;
        private Integer type;
        private String mediaUrl;
        private Long timestamp;

        public Long getSessionId() { return sessionId; }
        public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
        public Long getSenderId() { return senderId; }
        public void setSenderId(Long senderId) { this.senderId = senderId; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public Integer getType() { return type; }
        public void setType(Integer type) { this.type = type; }
        public String getMediaUrl() { return mediaUrl; }
        public void setMediaUrl(String mediaUrl) { this.mediaUrl = mediaUrl; }
        public Long getTimestamp() { return timestamp; }
        public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }
    }
}
