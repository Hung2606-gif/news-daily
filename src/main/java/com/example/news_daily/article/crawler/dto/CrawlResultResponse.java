package com.example.news_daily.article.crawler.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CrawlResultResponse {
    String source;
    int requested;
    int candidates;
    int imported;
    int skipped;
    int failed;
    String message;
    String details;
}

