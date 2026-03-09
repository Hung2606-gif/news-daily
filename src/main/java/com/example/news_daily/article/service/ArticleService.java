package com.example.news_daily.article.service;

import com.example.news_daily.article.dto.ArticleRequest;
import com.example.news_daily.article.entity.Article;

import java.util.List;

public interface ArticleService {

    Article createByAdmin(ArticleRequest request, String adminEmail);

  

    void delete(Long id);

    List<Article> getAll();

    List<Article> getAllForAdmin();

    Article getById(Long id);

    List<Article> searchPublished(String keyword);
}

