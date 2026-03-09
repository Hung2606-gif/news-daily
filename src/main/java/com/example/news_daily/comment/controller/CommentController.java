package com.example.news_daily.comment.controller;

import com.example.news_daily.comment.dto.CommentRequest;
import com.example.news_daily.comment.dto.CommentResponse;
import com.example.news_daily.comment.dto.CommentUpdateRequest;
import com.example.news_daily.comment.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public CommentResponse create(
            @Valid @RequestBody CommentRequest request,
            Authentication authentication
    ) {
        String username = authentication.getName();
        return commentService.create(request, username);
    }

    @GetMapping("/article/{articleId}")
    public List<CommentResponse> getByArticle(@PathVariable Long articleId) {
        return commentService.getByArticle(articleId);
    }

    @PutMapping({"/{commentId}", "/{commentId}/update"})
    public CommentResponse update(
            @PathVariable Long commentId,
            @Valid @RequestBody CommentUpdateRequest request,
            Authentication authentication
    ) {
        String username = authentication.getName();
        return commentService.update(commentId, request, username);
    }

    @PatchMapping({"/{commentId}", "/{commentId}/update"})
    public CommentResponse updateViaPatch(
            @PathVariable Long commentId,
            @Valid @RequestBody CommentUpdateRequest request,
            Authentication authentication
    ) {
        String username = authentication.getName();
        return commentService.update(commentId, request, username);
    }

    @DeleteMapping({"/{commentId}", "/{commentId}/delete"})
    public void delete(
            @PathVariable Long commentId,
            Authentication authentication
    ) {
        String username = authentication.getName();
        commentService.delete(commentId, username);
    }

    @PostMapping("/{commentId}/delete")
    public void deleteViaPost(
            @PathVariable Long commentId,
            Authentication authentication
    ) {
        String username = authentication.getName();
        commentService.delete(commentId, username);
    }

    @GetMapping("/me")
    public List<CommentResponse> getMyComments(Authentication authentication) {
        String username = authentication.getName();
        return commentService.getMyComments(username);
    }
}

