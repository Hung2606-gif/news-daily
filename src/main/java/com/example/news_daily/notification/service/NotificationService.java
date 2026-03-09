package com.example.news_daily.notification.service;

import com.example.news_daily.notification.dto.NotificationResponse;

import java.util.List;

public interface NotificationService {

    void createNotification(String message);

    List<NotificationResponse> getMyNotifications(String email, boolean unreadOnly);

    void markAsRead(Long id, String email);

    void markAllAsRead(String email);

    long getUnreadCount(String email);
}

