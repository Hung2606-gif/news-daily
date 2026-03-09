package com.example.news_daily.comment.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CommentResponse {

    private Long id;
    private String content;
    private String username;
    private String displayName;
    private Long articleId;
    private String articleTitle;
    private LocalDateTime createdAt;
}

