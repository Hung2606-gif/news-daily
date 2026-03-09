package com.example.news_daily.notification.websocket;

import com.example.news_daily.notification.entity.Notification;
import com.example.news_daily.common.util.TextEncodingUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper;
    private final Map<String, Set<WebSocketSession>> sessionsByEmail = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String email = (String) session.getAttributes().get("email");
        if (email == null || email.isBlank()) {
            try {
                session.close(CloseStatus.BAD_DATA);
            } catch (IOException ignored) {}
            return;
        }

        sessionsByEmail.computeIfAbsent(email, key -> ConcurrentHashMap.newKeySet()).add(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String email = (String) session.getAttributes().get("email");
        if (email == null) {
            return;
        }

        Set<WebSocketSession> userSessions = sessionsByEmail.get(email);
        if (userSessions == null) {
            return;
        }

        userSessions.remove(session);
        if (userSessions.isEmpty()) {
            sessionsByEmail.remove(email);
        }
    }

    public void sendToUser(String email, Notification notification) {

        Set<WebSocketSession> userSessions = sessionsByEmail.get(email);
        if (userSessions == null || userSessions.isEmpty()) {
            return;
        }

        NotificationSocketPayload payload = new NotificationSocketPayload(
                notification.getId(),
                TextEncodingUtils.normalizeNotificationMessage(notification.getMessage()),
                notification.getArticleId(),
                notification.getCreatedAt(),
                notification.isRead()
        );
        String json;
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (Exception ignored) {
            return;
        }

        for (WebSocketSession session : userSessions) {
            if (!session.isOpen()) {
                continue;
            }
            try {
                session.sendMessage(new TextMessage(json));
            } catch (IOException ignored) {}
        }
    }

    private record NotificationSocketPayload(Long id, String message, Long articleId, LocalDateTime createdAt, boolean isRead) {}
}

