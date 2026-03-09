package com.example.news_daily.article.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ArticleResponse {

    private Long id;
    private String title;
    private String topic;
    private String description;
    private String content;
    private String thumbnail;
    private String authorName;
    private LocalDateTime createdAt;
}

