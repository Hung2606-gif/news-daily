package com.example.news_daily.notification.listener;

import com.example.news_daily.article.event.ArticlePublishedEvent;
import com.example.news_daily.common.util.TextEncodingUtils;
import com.example.news_daily.notification.entity.Notification;
import com.example.news_daily.notification.repository.NotificationRepository;
import com.example.news_daily.notification.websocket.NotificationWebSocketHandler;
import com.example.news_daily.user.entity.User;
import com.example.news_daily.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class NotificationListener {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationWebSocketHandler notificationWebSocketHandler;

    @EventListener
    public void handleArticlePublished(ArticlePublishedEvent event) {
        List<User> users = userRepository.findAll();

        String title = TextEncodingUtils.sanitizeTitle(event.getArticle().getTitle());
        String message = (title == null || title.isBlank())
                ? "B\u00e0i vi\u1ebft m\u1edbi"
                : "B\u00e0i vi\u1ebft m\u1edbi: " + title;

        for (User user : users) {
            Notification notification = Notification.builder()
                    .message(message)
                    .user(user)
                    .isRead(false)
                    .articleId(event.getArticle().getId())
                    .createdAt(LocalDateTime.now())
                    .build();

            Notification saved = notificationRepository.save(notification);
            notificationWebSocketHandler.sendToUser(user.getEmail(), saved);
        }
    }
}
