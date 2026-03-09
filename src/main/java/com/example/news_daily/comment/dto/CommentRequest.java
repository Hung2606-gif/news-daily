package com.example.news_daily.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CommentRequest {
    @NotBlank(message = "Comment content is required")
    @Size(max = 2000, message = "Comment content must be <= 2000 characters")
    private String content;

    @NotNull(message = "Article id is required")
    private Long articleId;
}

