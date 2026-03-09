package com.example.news_daily.article.crawler.service.impl;

import com.example.news_daily.article.crawler.dto.CrawlResultResponse;
import com.example.news_daily.article.crawler.service.VnExpressCrawlerService;
import com.example.news_daily.article.entity.Article;
import com.example.news_daily.article.event.ArticlePublishedEvent;
import com.example.news_daily.article.repository.ArticleRepository;
import com.example.news_daily.common.util.TextEncodingUtils;
import com.example.news_daily.user.entity.Role;
import com.example.news_daily.user.entity.User;
import com.example.news_daily.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
@RequiredArgsConstructor
public class VnExpressCrawlerServiceImpl implements VnExpressCrawlerService {

    private static final String SOURCE_NAME = "vnexpress.net";
    private static final String BASE_URL = "https://vnexpress.net/";
    private static final int TIMEOUT_MS = 20000;
    private static final int MAX_LIMIT = 50;
    private static final List<String> USER_AGENTS = List.of(
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/137.0.0.0 Safari/537.36",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:138.0) Gecko/20100101 Firefox/138.0",
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 13_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.5 Safari/605.1.15"
    );
    private static final Pattern ARTICLE_URL_PATTERN =
            Pattern.compile("^https://(?:www\\.)?vnexpress\\.net/.+-\\d+\\.html$");
    private static final Pattern ARTICLE_ID_PATTERN = Pattern.compile("-(\\d+)\\.html$");

    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Value("${app.crawler.vnexpress.author-email:hung06@gmail.com}")
    private String crawlerAuthorEmail;

    @Value("${app.crawler.vnexpress.author-name:System Crawler}")
    private String crawlerAuthorName;

    @Override
    @Transactional
    public CrawlResultResponse crawlLatest(int limit) {
        int requested = sanitizeLimit(limit);
        User crawlerAuthor = resolveCrawlerAuthor();

        int imported = 0;
        int repaired = 0;
        int skipped = 0;
        int failed = 0;
        String lastError = null;
        String fetchWarning = null;

        Set<String> candidateUrls = new LinkedHashSet<>(fetchRefreshCandidatesFromDatabase(requested));
        try {
            candidateUrls.addAll(fetchCandidateUrls(requested));
        } catch (IOException ex) {
            fetchWarning = "Failed to fetch VnExpress homepage: " + ex.getMessage();
        }

        if (candidateUrls.isEmpty()) {
            String details = !isBlank(fetchWarning)
                    ? fetchWarning
                    : "Check website structure changes or bot blocking.";
            return CrawlResultResponse.builder()
                    .source(SOURCE_NAME)
                    .requested(requested)
                    .candidates(0)
                    .imported(0)
                    .skipped(0)
                    .failed(requested)
                    .message("No candidate article URL found from VnExpress homepage.")
                    .details(details)
                    .build();
        }

        for (String sourceUrl : candidateUrls) {
            if (imported + repaired >= requested) {
                break;
            }

            Article existing = articleRepository.findBySourceUrl(sourceUrl).orElse(null);
            if (existing == null) {
                String sourceIdSuffix = extractSourceIdSuffix(sourceUrl);
                if (sourceIdSuffix != null) {
                    existing = articleRepository.findFirstBySourceUrlEndingWithOrderByCreatedAtDesc(sourceIdSuffix)
                            .orElse(null);
                }
            }
            if (existing != null && !needsRefresh(existing)) {
                skipped++;
                continue;
            }

            try {
                Document articleDoc = connect(sourceUrl);
                String title = extractTitle(articleDoc);
                ExtractedContent extractedContent = extractContent(articleDoc);
                String content = extractedContent.contentHtml();
                String thumbnail = firstNonBlank(
                        extractThumbnail(articleDoc),
                        extractedContent.firstImageUrl()
                );

                if (!containsImageTag(content) && !isBlank(thumbnail)) {
                    content = imageFigureHtml(thumbnail) + "\n\n" + content;
                }

                if (isBlank(title) || isBlank(content) || isBlank(thumbnail)) {
                    failed++;
                    lastError = "Missing title/content/thumbnail from URL: " + sourceUrl;
                    continue;
                }

                Article article = existing == null ? Article.builder()
                        .sourceUrl(sourceUrl)
                        .author(crawlerAuthor)
                        .published(true)
                        .createdAt(LocalDateTime.now())
                        .build() : existing;

                article.setTitle(title);
                article.setTopic(extractTopic(articleDoc));
                article.setContent(content);
                article.setThumbnail(thumbnail);
                if (article.getAuthor() == null) {
                    article.setAuthor(crawlerAuthor);
                }
                if (article.getCreatedAt() == null) {
                    article.setCreatedAt(LocalDateTime.now());
                }
                article.setPublished(true);

                articleRepository.save(article);
                if (existing == null) {
                    imported++;
                    eventPublisher.publishEvent(new ArticlePublishedEvent(this, article));
                } else {
                    repaired++;
                }
            } catch (Exception ex) {
                failed++;
                lastError = "URL: " + sourceUrl + " -> " + ex.getClass().getSimpleName() + ": " + ex.getMessage();
                log.warn("Crawl failed for {}: {}", sourceUrl, ex.getMessage());
            }
        }

        String message = (imported == 0 && repaired == 0)
                ? "No new article was imported. candidates=" + candidateUrls.size()
                : "Imported " + imported + " new article(s), refreshed/repaired " + repaired + " article(s) from " + SOURCE_NAME + ".";

        return CrawlResultResponse.builder()
                .source(SOURCE_NAME)
                .requested(requested)
                .candidates(candidateUrls.size())
                .imported(imported)
                .skipped(skipped)
                .failed(failed)
                .message(message)
                .details(firstNonBlank(lastError, fetchWarning))
                .build();
    }

    private Set<String> fetchCandidateUrls(int requested) throws IOException {
        Document homepage = connect(BASE_URL);
        Elements links = homepage.select("a[href]");

        Set<String> urls = new LinkedHashSet<>();
        for (Element link : links) {
            String normalized = normalizeArticleUrl(link.absUrl("href"));
            if (normalized == null) {
                continue;
            }
            urls.add(normalized);
            if (urls.size() >= requested * 6) {
                break;
            }
        }
        return urls;
    }

    private Set<String> fetchRefreshCandidatesFromDatabase(int requested) {
        int pageSize = Math.min(Math.max(requested * 20, 40), 400);
        List<Article> recentArticles = articleRepository.findByPublishedTrueAndSourceUrlContainingOrderByCreatedAtDesc(
                SOURCE_NAME,
                PageRequest.of(0, pageSize)
        );

        Set<String> urls = new LinkedHashSet<>();
        for (Article article : recentArticles) {
            if (!needsRefresh(article)) {
                continue;
            }
            String normalized = normalizeArticleUrl(article.getSourceUrl());
            if (normalized == null) {
                continue;
            }
            urls.add(normalized);
            if (urls.size() >= requested * 8) {
                break;
            }
        }
        return urls;
    }

    private Document connect(String url) throws IOException {
        IOException lastError = null;
        for (String userAgent : USER_AGENTS) {
            try {
                Document doc = Jsoup.connect(url)
                        .timeout(TIMEOUT_MS)
                        .userAgent(userAgent)
                        .referrer("https://www.google.com/")
                        .header("Accept-Language", "vi-VN,vi;q=0.9,en-US;q=0.8,en;q=0.7")
                        .followRedirects(true)
                        .get();

                if (looksBlocked(doc)) {
                    lastError = new IOException("Blocked/redirected to error page by source site.");
                    continue;
                }
                return doc;
            } catch (IOException ex) {
                lastError = ex;
            }
        }

        if (lastError != null) {
            throw lastError;
        }
        throw new IOException("Cannot connect to source URL: " + url);
    }

    private User resolveCrawlerAuthor() {
        return userRepository.findByEmailIgnoreCase(crawlerAuthorEmail)
                .orElseGet(() -> userRepository.save(User.builder()
                        .email(crawlerAuthorEmail)
                        .fullName(crawlerAuthorName)
                        .role(Role.ADMIN)
                        .build()));
    }

    private String normalizeArticleUrl(String rawUrl) {
        if (isBlank(rawUrl)) {
            return null;
        }

        int hashIndex = rawUrl.indexOf('#');
        String noHash = hashIndex >= 0 ? rawUrl.substring(0, hashIndex) : rawUrl;
        int queryIndex = noHash.indexOf('?');
        String url = queryIndex >= 0 ? noHash.substring(0, queryIndex) : noHash;
        if (url.startsWith("http://")) {
            url = "https://" + url.substring("http://".length());
        }
        String lowered = url.toLowerCase();
        if (lowered.contains("/tac-gia/")) {
            return null;
        }

        if (!ARTICLE_URL_PATTERN.matcher(url).matches()) {
            return null;
        }

        return url;
    }

    private String extractTitle(Document doc) {
        return TextEncodingUtils.sanitizeTitle(firstNonBlank(
                doc.select("meta[property=og:title]").attr("content"),
                doc.select("h1.title-detail").text(),
                doc.title()
        ));
    }

    private String extractTopic(Document doc) {
        String metaTopic = TextEncodingUtils.repairUtf8Mojibake(doc.select("meta[property=article:section]").attr("content"));
        if (!isBlank(metaTopic)) {
            return metaTopic.trim();
        }

        List<String> breadcrumb = doc.select("ul.breadcrumb li a, .breadcrumb li a")
                .eachText()
                .stream()
                .map(TextEncodingUtils::repairUtf8Mojibake)
                .map(String::trim)
                .filter(text -> !text.isBlank())
                .filter(text -> !"Trang chÃƒÂ¡Ã‚Â»Ã‚Â§".equalsIgnoreCase(text))
                .filter(text -> !"Trang chu".equalsIgnoreCase(text))
                .toList();

        if (!breadcrumb.isEmpty()) {
            return breadcrumb.get(breadcrumb.size() - 1);
        }

        return "Tin tong hop";
    }

    private String extractThumbnail(Document doc) {
        String thumbnail = firstNonBlank(
                doc.select("meta[property=og:image]").attr("content"),
                doc.select("meta[name=twitter:image]").attr("content")
        );
        return isBlank(thumbnail) ? null : thumbnail.trim();
    }

    private ExtractedContent extractContent(Document doc) {
        String description = normalizeText(doc.select("p.description").text());
        Set<String> seenParagraphs = new LinkedHashSet<>();
        Set<String> seenImages = new LinkedHashSet<>();
        StringBuilder contentBuilder = new StringBuilder();

        appendParagraphBlock(contentBuilder, seenParagraphs, description, true);

        Element articleBody = firstNonNull(
                doc.selectFirst("article.fck_detail"),
                doc.selectFirst("article .fck_detail"),
                doc.selectFirst(".fck_detail"),
                doc.selectFirst("article[itemprop=articleBody]")
        );

        if (articleBody != null) {
            Elements blocks = articleBody.select("p, figure, table.tplCaption, img");
            for (Element block : blocks) {
                if ("p".equals(block.tagName())) {
                    appendParagraphBlock(contentBuilder, seenParagraphs, normalizeText(block.text()), false);
                    continue;
                }

                String imageUrl = extractImageUrl(block);
                if (!isBlank(imageUrl) && seenImages.add(imageUrl)) {
                    appendImageBlock(contentBuilder, imageUrl);
                }
            }
        }

        if (contentBuilder.length() == 0) {
            Elements fallbackParagraphs = doc.select("article.fck_detail p.Normal, article.fck_detail p, .fck_detail p, article p");
            for (String paragraph : fallbackParagraphs.eachText()) {
                appendParagraphBlock(contentBuilder, seenParagraphs, normalizeText(paragraph), false);
            }
        }

        if (seenImages.isEmpty()) {
            String fallbackImage = extractImageUrl(doc);
            if (!isBlank(fallbackImage)) {
                seenImages.add(fallbackImage);
            }
        }

        return new ExtractedContent(
                contentBuilder.toString().trim(),
                seenImages.stream().findFirst().orElse("")
        );
    }

    private int sanitizeLimit(int limit) {
        if (limit < 1) {
            return 1;
        }
        return Math.min(limit, MAX_LIMIT);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (!isBlank(value)) {
                return value.trim();
            }
        }
        return "";
    }

    private boolean isCorruptedArticle(Article article) {
        return TextEncodingUtils.looksLikeMojibake(article.getTitle())
                || TextEncodingUtils.looksLikeMojibake(article.getTopic())
                || TextEncodingUtils.looksLikeMojibake(article.getContent());
    }

    private boolean needsRefresh(Article article) {
        if (isCorruptedArticle(article)) {
            return true;
        }
        String content = article.getContent();
        if (isBlank(content)) {
            return true;
        }
        if (isFromVnExpress(article) && !containsImageTag(content)) {
            return true;
        }
        return !content.contains("\n\n") && !containsImageTag(content);
    }

    private String extractSourceIdSuffix(String sourceUrl) {
        if (isBlank(sourceUrl)) {
            return null;
        }
        Matcher matcher = ARTICLE_ID_PATTERN.matcher(sourceUrl);
        if (!matcher.find()) {
            return null;
        }
        return "-" + matcher.group(1) + ".html";
    }

    private String normalizeText(String value) {
        String repaired = TextEncodingUtils.repairUtf8Mojibake(value);
        return repaired == null ? "" : repaired.trim();
    }

    private boolean isFromVnExpress(Article article) {
        if (article == null) {
            return false;
        }
        String sourceUrl = article.getSourceUrl();
        return sourceUrl != null && sourceUrl.contains("vnexpress.net");
    }

    private void appendParagraphBlock(StringBuilder contentBuilder, Set<String> seenParagraphs, String text, boolean allowShort) {
        if (isBlank(text)) {
            return;
        }
        if (!allowShort && text.length() < 25) {
            return;
        }
        if (isReadMoreText(text)) {
            return;
        }
        if (!seenParagraphs.add(text)) {
            return;
        }

        if (contentBuilder.length() > 0) {
            contentBuilder.append("\n\n");
        }
        contentBuilder.append("<p>")
                .append(escapeHtml(text))
                .append("</p>");
    }

    private void appendImageBlock(StringBuilder contentBuilder, String imageUrl) {
        if (isBlank(imageUrl)) {
            return;
        }
        if (contentBuilder.length() > 0) {
            contentBuilder.append("\n\n");
        }
        contentBuilder.append(imageFigureHtml(imageUrl));
    }

    private String extractImageUrl(Element scope) {
        if (scope == null) {
            return "";
        }
        Element img = "img".equals(scope.tagName()) ? scope : scope.selectFirst("img");
        if (img == null) {
            return "";
        }

        return firstNonBlank(
                img.absUrl("data-src"),
                img.absUrl("data-original"),
                img.absUrl("data-thumb"),
                img.absUrl("src"),
                img.attr("data-src"),
                img.attr("data-original"),
                img.attr("data-thumb"),
                img.attr("src")
        );
    }

    private boolean containsImageTag(String html) {
        return !isBlank(html) && html.toLowerCase().contains("<img");
    }

    private boolean looksBlocked(Document doc) {
        if (doc == null) {
            return true;
        }

        String location = doc.location() == null ? "" : doc.location().toLowerCase();
        if (location.contains("/error.html")) {
            return true;
        }

        String title = doc.title() == null ? "" : doc.title().toLowerCase();
        return title.contains("too many requests") || title.contains("access denied");
    }

    private boolean isReadMoreText(String text) {
        if (isBlank(text)) {
            return false;
        }
        String lower = text.toLowerCase();
        return lower.startsWith("xem them")
                || lower.startsWith("xem th");
    }

    private String imageFigureHtml(String imageUrl) {
        return "<figure><img src=\"" + escapeHtml(imageUrl) + "\" alt=\"\" loading=\"lazy\" /></figure>";
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private Element firstNonNull(Element... elements) {
        for (Element element : elements) {
            if (element != null) {
                return element;
            }
        }
        return null;
    }

    private record ExtractedContent(String contentHtml, String firstImageUrl) {
    }
}

