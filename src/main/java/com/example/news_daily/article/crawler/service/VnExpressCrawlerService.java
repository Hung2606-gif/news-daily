package com.example.news_daily.article.crawler.service;

import com.example.news_daily.article.crawler.dto.CrawlResultResponse;

public interface VnExpressCrawlerService {
    CrawlResultResponse crawlLatest(int limit);
}

