package com.example.news_daily.article.service.impl;

import com.example.news_daily.article.dto.ArticleRequest;
import com.example.news_daily.article.entity.Article;
import com.example.news_daily.article.event.ArticlePublishedEvent;
import com.example.news_daily.article.repository.ArticleRepository;
import com.example.news_daily.article.service.ArticleService;
import com.example.news_daily.comment.repository.CommentRepository;
import com.example.news_daily.user.entity.User;
import com.example.news_daily.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private static final Pattern SOURCE_ARTICLE_ID_PATTERN = Pattern.compile("-(\\d+)\\.html$");

    private final ArticleRepository articleRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public Article createByAdmin(ArticleRequest request, String adminEmail) {
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin user not found"));

        Article article = Article.builder()
                .title(request.getTitle())
                .topic(request.getTopic())
                .content(resolveDescription(request))
                .thumbnail(null)
                .author(admin)
                .published(true)
                .createdAt(LocalDateTime.now())
                .build();

        articleRepository.save(article);
        eventPublisher.publishEvent(new ArticlePublishedEvent(this, article));

        return article;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        commentRepository.deleteByArticleId(id);
        articleRepository.deleteById(id);
    }

    @Override
    public List<Article> getAll() {
        return deduplicateBySourceArticleId(articleRepository.findByPublishedTrueOrderByCreatedAtDesc());
    }

    @Override
    public List<Article> getAllForAdmin() {
        return articleRepository.findAll();
    }

    @Override
    public Article getById(Long id) {
        Article article = articleRepository.findByIdAndPublishedTrue(id)
                .orElseThrow(() -> new RuntimeException("Article not found"));

        String suffix = extractSourceIdSuffix(article.getSourceUrl());
        if (suffix == null) {
            return article;
        }

        List<Article> siblings = articleRepository.findBySourceUrlEndingWithOrderByCreatedAtDesc(suffix);
        if (siblings.isEmpty()) {
            return article;
        }

        Article best = siblings.stream()
                .max(this::compareByContentQualityThenCreatedAt)
                .orElse(article);
        if (best.getId() != null && best.getId().equals(article.getId())) {
            return article;
        }

        if (!isClearlyBetter(best, article)) {
            return article;
        }

        article.setTitle(best.getTitle());
        article.setTopic(best.getTopic());
        article.setContent(best.getContent());
        article.setThumbnail(best.getThumbnail());
        return article;
    }

    @Override
    public List<Article> searchPublished(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return List.of();
        }
        return deduplicateBySourceArticleId(articleRepository.searchPublishedByKeyword(keyword.trim()));
    }

    private String resolveDescription(ArticleRequest request) {
        if (request.getDescription() != null && !request.getDescription().isBlank()) {
            return request.getDescription().trim();
        }
        return request.getContent();
    }

    private List<Article> deduplicateBySourceArticleId(List<Article> articles) {
        Map<String, Article> bestByKey = new LinkedHashMap<>();
        for (Article article : articles) {
            String key = articleIdentityKey(article);
            Article current = bestByKey.get(key);
            if (current == null || compareByContentQualityThenCreatedAt(article, current) > 0) {
                bestByKey.put(key, article);
            }
        }

        return bestByKey.values()
                .stream()
                .sorted(Comparator.comparing(Article::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .toList();
    }

    private String articleIdentityKey(Article article) {
        String suffix = extractSourceIdSuffix(article != null ? article.getSourceUrl() : null);
        if (suffix != null) {
            return "source" + suffix;
        }
        Long id = article != null ? article.getId() : null;
        return "db:" + (id != null ? id : 0L);
    }

    private String extractSourceIdSuffix(String sourceUrl) {
        if (sourceUrl == null || sourceUrl.isBlank()) {
            return null;
        }
        Matcher matcher = SOURCE_ARTICLE_ID_PATTERN.matcher(sourceUrl);
        if (!matcher.find()) {
            return null;
        }
        return "-" + matcher.group(1) + ".html";
    }

    private int compareByContentQualityThenCreatedAt(Article left, Article right) {
        int leftScore = contentQualityScore(left);
        int rightScore = contentQualityScore(right);
        if (leftScore != rightScore) {
            return Integer.compare(leftScore, rightScore);
        }
        LocalDateTime leftCreated = left != null ? left.getCreatedAt() : null;
        LocalDateTime rightCreated = right != null ? right.getCreatedAt() : null;
        return Comparator.nullsLast(LocalDateTime::compareTo).compare(leftCreated, rightCreated);
    }

    private int contentQualityScore(Article article) {
        String content = article != null ? article.getContent() : null;
        if (content == null || content.isBlank()) {
            return 0;
        }
        int lengthScore = Math.min(content.length(), 10000);
        int paragraphBonus = content.contains("\n\n") ? 20000 : 0;
        return paragraphBonus + lengthScore;
    }

    private boolean isClearlyBetter(Article candidate, Article current) {
        return contentQualityScore(candidate) >= contentQualityScore(current) + 500;
    }
}

