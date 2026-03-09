package com.example.news_daily.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CommentUpdateRequest {

    @NotBlank(message = "Comment content is required")
    @Size(max = 2000, message = "Comment content must be <= 2000 characters")
    private String content;
}

