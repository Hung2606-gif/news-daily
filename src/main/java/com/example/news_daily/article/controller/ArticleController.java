package com.example.news_daily.article.controller;

import com.example.news_daily.article.dto.ArticleResponse;
import com.example.news_daily.article.entity.Article;
import com.example.news_daily.article.service.ArticleService;
import com.example.news_daily.common.util.TextEncodingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    @GetMapping
    public List<ArticleResponse> getAll() {
        return articleService.getAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public ArticleResponse getDetail(@PathVariable Long id) {
        return mapToResponse(articleService.getById(id));
    }

    @GetMapping("/search")
    public List<ArticleResponse> search(@RequestParam("keyword") String keyword) {
        return articleService.searchPublished(keyword)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private ArticleResponse mapToResponse(Article article) {
        String title = TextEncodingUtils.sanitizeTitle(article.getTitle());
        String topic = TextEncodingUtils.repairUtf8Mojibake(article.getTopic());
        String description = TextEncodingUtils.repairUtf8Mojibake(article.getContent());
        String authorName = article.getAuthor() != null
                ? TextEncodingUtils.repairUtf8Mojibake(article.getAuthor().getFullName())
                : null;

        return ArticleResponse.builder()
                .id(article.getId())
                .title(title)
                .topic(topic)
                .description(description)
                .content(description)
                .thumbnail(article.getThumbnail())
                .authorName(authorName)
                .createdAt(article.getCreatedAt())
                .build();
    }
}

