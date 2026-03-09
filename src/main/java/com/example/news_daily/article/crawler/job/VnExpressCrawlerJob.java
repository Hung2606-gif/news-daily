package com.example.news_daily.article.crawler.job;

import com.example.news_daily.article.crawler.service.VnExpressCrawlerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VnExpressCrawlerJob {

    private final VnExpressCrawlerService vnExpressCrawlerService;

    @Value("${app.crawler.vnexpress.enabled:true}")
    private boolean enabled;

    @Value("${app.crawler.vnexpress.limit:10}")
    private int limit;

    @Scheduled(
            cron = "${app.crawler.vnexpress.cron:0 */5 * * * *}",
            zone = "${app.crawler.vnexpress.zone:Asia/Bangkok}"
    )
    public void crawlOnSchedule() {
        if (!enabled) {
            return;
        }
        vnExpressCrawlerService.crawlLatest(limit);
    }
}

