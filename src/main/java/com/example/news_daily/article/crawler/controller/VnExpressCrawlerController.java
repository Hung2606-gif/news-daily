package com.example.news_daily.article.crawler.controller;

import com.example.news_daily.article.crawler.dto.CrawlResultResponse;
import com.example.news_daily.article.crawler.service.VnExpressCrawlerService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/crawler")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasRole('ADMIN')")
public class VnExpressCrawlerController {

    private final VnExpressCrawlerService vnExpressCrawlerService;

    @PostMapping("/vnexpress")
    public CrawlResultResponse crawlVnExpress(
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit
    ) {
        return vnExpressCrawlerService.crawlLatest(limit);
    }
}

