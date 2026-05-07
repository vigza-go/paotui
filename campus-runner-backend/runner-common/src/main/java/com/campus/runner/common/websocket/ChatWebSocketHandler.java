package com.campus.runner.common.websocket;

import cn.hutool.core.util.StrUtil;
import com.campus.runner.common.utils.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private ObjectMapper objectMapper;

    // 用户ID -> WebSocketSession 映射
    private final Map<Long, WebSocketSession> userSessions = new ConcurrentHashMap<>();
    // SessionID -> 用户ID 映射
    private final Map<String, Long> sessionUserMap = new ConcurrentHashMap<>();
    // 用户订阅的会话列表
    private final Map<Long, Set<Long>> userSubscriptions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long userId = getUserIdFromSession(session);
        if (userId == null) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }

        userSessions.put(userId, session);
        sessionUserMap.put(session.getId(), userId);
        userSubscriptions.put(userId, new CopyOnWriteArraySet<>());

        // 发送连接成功消息
        sendMessage(session, "CONNECTED", "连接成功", null);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        Long userId = sessionUserMap.get(session.getId());
        if (userId == null) {
            return;
        }

        String payload = message.getPayload();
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

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Long userId = sessionUserMap.remove(session.getId());
        if (userId != null) {
            userSessions.remove(userId);
            userSubscriptions.remove(userId);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        afterConnectionClosed(session, CloseStatus.SERVER_ERROR);
    }

    /**
     * 订阅聊天会话
     */
    private void handleSubscribeSession(Long userId, Long chatSessionId) {
        if (chatSessionId == null) {
            return;
        }
        Set<Long> subscriptions = userSubscriptions.get(userId);
        if (subscriptions != null) {
            subscriptions.add(chatSessionId);
        }
        try {
            sendMessage(userSessions.get(userId), "SUBSCRIBED", "已订阅会话:" + chatSessionId, chatSessionId);
        } catch (IOException e) {
            // 忽略发送失败
        }
    }

    /**
     * 取消订阅聊天会话
     */
    private void handleUnsubscribeSession(Long userId, Long chatSessionId) {
        if (chatSessionId == null) {
            return;
        }
        Set<Long> subscriptions = userSubscriptions.get(userId);
        if (subscriptions != null) {
            subscriptions.remove(chatSessionId);
        }
    }

    /**
     * 处理聊天消息
     */
    private void handleChatMessage(Long senderId, WebSocketMessage wsMessage) {
        Long chatSessionId = wsMessage.getSessionId();
        if (chatSessionId == null) {
            return;
        }

        // 查找订阅了同一会话的其他用户
        for (Map.Entry<Long, Set<Long>> entry : userSubscriptions.entrySet()) {
            Long userId = entry.getKey();
            Set<Long> sessions = entry.getValue();

            // 排除发送者，但需要广播给订阅该会话的所有用户
            if (sessions.contains(chatSessionId)) {
                WebSocketSession targetSession = userSessions.get(userId);
                if (targetSession != null && targetSession.isOpen()) {
                    try {
                        // 构造消息体，添加发送者信息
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

    /**
     * 发送消息给指定会话的所有订阅者（包括发送者）
     */
    public void broadcastToSession(Long chatSessionId, Object data) {
        for (Map.Entry<Long, Set<Long>> entry : userSubscriptions.entrySet()) {
            if (entry.getValue().contains(chatSessionId)) {
                WebSocketSession session = userSessions.get(entry.getKey());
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

    /**
     * 发送消息给指定用户
     */
    public void sendToUser(Long userId, String type, String info, Object data) {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                sendMessage(session, type, info, data);
            } catch (IOException e) {
                // 忽略
            }
        }
    }

    private void sendMessage(WebSocketSession session, String type, String info, Object data) throws IOException {
        WebSocketMessage response = new WebSocketMessage();
        response.setType(type);
        response.setInfo(info);
        response.setData(data);
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
    }

    private Long getUserIdFromSession(WebSocketSession session) {
        String token = extractToken(session.getUri().toString());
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

    private String extractToken(String uri) {
        if (uri == null) {
            return null;
        }
        int idx = uri.indexOf("token=");
        if (idx > 0) {
            return uri.substring(idx + 6);
        }
        return null;
    }

    /**
     * WebSocket消息结构
     */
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

    /**
     * 聊天消息内容
     */
    public static class ChatMessageContent {
        private Long sessionId;
        private Long senderId;
        private String content;
        private Integer type;
        private Long timestamp;

        public Long getSessionId() { return sessionId; }
        public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
        public Long getSenderId() { return senderId; }
        public void setSenderId(Long senderId) { this.senderId = senderId; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public Integer getType() { return type; }
        public void setType(Integer type) { this.type = type; }
        public Long getTimestamp() { return timestamp; }
        public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }
    }
}
