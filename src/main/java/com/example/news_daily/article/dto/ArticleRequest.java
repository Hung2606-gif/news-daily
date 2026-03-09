package com.example.news_daily.article.dto;

import lombok.Data;

@Data
public class ArticleRequest {
    private String title;
    private String topic;
    private String description;
    private String content;
    private String thumbnail;
}

