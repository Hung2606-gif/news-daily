package com.example.news_daily.comment.service.impl;

import com.example.news_daily.article.entity.Article;
import com.example.news_daily.article.repository.ArticleRepository;
import com.example.news_daily.comment.dto.CommentRequest;
import com.example.news_daily.comment.dto.CommentResponse;
import com.example.news_daily.comment.dto.CommentUpdateRequest;
import com.example.news_daily.comment.entity.Comment;
import com.example.news_daily.comment.event.CommentCreatedEvent;
import com.example.news_daily.comment.repository.CommentRepository;
import com.example.news_daily.comment.service.CommentService;
import com.example.news_daily.user.entity.Role;
import com.example.news_daily.user.entity.User;
import com.example.news_daily.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public CommentResponse create(CommentRequest request, String username) {

        User user = getUserByEmail(username);

        Article article = articleRepository.findById(request.getArticleId())
                .orElseThrow();

        Comment comment = Comment.builder()
                .content(request.getContent().trim())
                .article(article)
                .user(user)
                .createdAt(LocalDateTime.now())
                .build();

        commentRepository.save(comment);

        eventPublisher.publishEvent(
                new CommentCreatedEvent(this, comment)
        );

        return mapToResponse(comment);
    }

    @Override
    public CommentResponse update(Long commentId, CommentUpdateRequest request, String username) {
        User actor = getUserByEmail(username);
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        validateCanManageComment(comment, actor);

        comment.setContent(request.getContent().trim());
        commentRepository.save(comment);

        return mapToResponse(comment);
    }

    @Override
    public void delete(Long commentId, String username) {
        User actor = getUserByEmail(username);
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        validateCanManageComment(comment, actor);
        commentRepository.delete(comment);
    }

    @Override
    public List<CommentResponse> getByArticle(Long articleId) {
        return commentRepository
                .findByArticleIdOrderByCreatedAtDesc(articleId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<CommentResponse> getMyComments(String username) {
        return commentRepository
                .findTop3ByUserEmailOrderByCreatedAtDesc(username)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private void validateCanManageComment(Comment comment, User actor) {
        if (actor.getRole() == Role.ADMIN) {
            return;
        }

        String actorEmail = actor.getEmail();
        String ownerEmail = comment.getUser() != null ? comment.getUser().getEmail() : null;

        if (actorEmail == null || ownerEmail == null || !ownerEmail.equalsIgnoreCase(actorEmail)) {
            throw new RuntimeException("You are not allowed to modify this comment");
        }
    }

    private CommentResponse mapToResponse(Comment comment) {
        String displayName = comment.getUser().getFullName();
        if (displayName == null || displayName.isBlank()) {
            displayName = comment.getUser().getEmail();
        }

        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .username(comment.getUser().getEmail())
                .displayName(displayName)
                .articleId(comment.getArticle().getId())
                .articleTitle(comment.getArticle().getTitle())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}

