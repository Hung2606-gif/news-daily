package com.example.news_daily.comment.service;

import com.example.news_daily.comment.dto.CommentRequest;
import com.example.news_daily.comment.dto.CommentResponse;
import com.example.news_daily.comment.dto.CommentUpdateRequest;

import java.util.List;

public interface CommentService {

    CommentResponse create(CommentRequest request, String username);

    CommentResponse update(Long commentId, CommentUpdateRequest request, String username);

    void delete(Long commentId, String username);

    List<CommentResponse> getByArticle(Long articleId);

    List<CommentResponse> getMyComments(String username);
}

