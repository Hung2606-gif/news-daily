package com.example.news_daily.comment.repository;

import com.example.news_daily.comment.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByArticleIdOrderByCreatedAtDesc(Long articleId);

    List<Comment> findByUserEmailOrderByCreatedAtDesc(String email);
    
    List<Comment> findTop3ByUserEmailOrderByCreatedAtDesc(String email);

    @Transactional
    void deleteByArticleId(Long articleId);
}

