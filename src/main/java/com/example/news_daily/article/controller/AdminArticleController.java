package com.example.news_daily.article.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.news_daily.article.dto.ArticleRequest;
import com.example.news_daily.article.dto.ArticleResponse;
import com.example.news_daily.article.entity.Article;
import com.example.news_daily.article.service.ArticleService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/articles")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminArticleController {

    private final ArticleService articleService;

    @PostMapping
    public ArticleResponse create(
            @RequestBody ArticleRequest request,
            Authentication authentication
    ) {
        return mapToResponse(articleService.createByAdmin(request, authentication.getName()));
    }

    

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        articleService.delete(id);
    }

    @GetMapping
    public List<ArticleResponse> getAll() {
        return articleService.getAllForAdmin()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private ArticleResponse mapToResponse(Article article) {
        String description = article.getContent();
        return ArticleResponse.builder()
                .id(article.getId())
                .title(article.getTitle())
                .topic(article.getTopic())
                .description(description)
                .content(description)
                .thumbnail(article.getThumbnail())
                .authorName(article.getAuthor() != null ? article.getAuthor().getFullName() : null)
                .createdAt(article.getCreatedAt())
                .build();
    }
}

