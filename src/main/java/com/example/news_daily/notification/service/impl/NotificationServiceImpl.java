package com.example.news_daily.notification.service.impl;

import com.example.news_daily.common.util.TextEncodingUtils;
import com.example.news_daily.notification.dto.NotificationResponse;
import com.example.news_daily.notification.entity.Notification;
import com.example.news_daily.notification.repository.NotificationRepository;
import com.example.news_daily.notification.service.NotificationService;
import com.example.news_daily.user.entity.User;
import com.example.news_daily.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Override
    public void createNotification(String message) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        Notification notification = Notification.builder()
                .message(message)
                .user(user)
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .build();

        notificationRepository.save(notification);
    }

    @Override
    public List<NotificationResponse> getMyNotifications(String email, boolean unreadOnly) {

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        List<Notification> notifications = unreadOnly
                ? notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user)
                : notificationRepository.findByUserOrderByCreatedAtDesc(user);

        return notifications.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public void markAsRead(Long id, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        Notification noti = notificationRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        noti.setRead(true);

        notificationRepository.save(noti);
    }

    @Override
    public void markAllAsRead(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow();

        List<Notification> notifications = notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user);
        if (notifications.isEmpty()) {
            return;
        }

        notifications.forEach(item -> item.setRead(true));
        notificationRepository.saveAll(notifications);
    }

    @Override
    public long getUnreadCount(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow();

        return notificationRepository.countByUserAndIsReadFalse(user);
    }

    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .message(TextEncodingUtils.normalizeNotificationMessage(notification.getMessage()))
                .isRead(notification.isRead())
                .articleId(notification.getArticleId())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}


