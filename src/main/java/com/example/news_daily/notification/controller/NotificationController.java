package com.example.news_daily.notification.controller;

import com.example.news_daily.notification.dto.NotificationResponse;
import com.example.news_daily.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public List<NotificationResponse> myNotifications(
            Authentication authentication,
            @RequestParam(name = "unreadOnly", defaultValue = "false") boolean unreadOnly
    ) {

        return notificationService.getMyNotifications(authentication.getName(), unreadOnly);
    }

    @PutMapping("/{id}/read")
    public void markAsRead(@PathVariable Long id, Authentication authentication) {
        notificationService.markAsRead(id, authentication.getName());
    }

    @PutMapping("/read-all")
    public void markAllAsRead(Authentication authentication) {
        notificationService.markAllAsRead(authentication.getName());
    }

    @GetMapping("/unread-count")
    public long getUnreadCount(Authentication authentication) {
        return notificationService.getUnreadCount(authentication.getName());
    }
}

