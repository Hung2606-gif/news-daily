package com.example.news_daily.common.security.ratelimit;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private static final String LOGIN_ENDPOINT = "/api/auth/login";

    @Value("${app.security.login-rate-limit.max-attempts:60}")
    private int maxAttempts;

    @Value("${app.security.login-rate-limit.window-seconds:60}")
    private long windowSeconds;

    private final ConcurrentHashMap<String, WindowCounter> counters = new ConcurrentHashMap<>();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !LOGIN_ENDPOINT.equals(request.getRequestURI())
                || !"POST".equalsIgnoreCase(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String clientKey = resolveClientKey(request);
        long now = System.currentTimeMillis();
        long windowMillis = windowSeconds * 1000;

        WindowCounter counter = counters.computeIfAbsent(clientKey, ignored -> new WindowCounter(now));
        if (!counter.tryAcquire(now, maxAttempts, windowMillis)) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"message\":\"Too many login attempts. Please retry later.\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String resolveClientKey(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            int commaIndex = forwardedFor.indexOf(',');
            return (commaIndex >= 0 ? forwardedFor.substring(0, commaIndex) : forwardedFor).trim();
        }
        return request.getRemoteAddr();
    }

    private static final class WindowCounter {
        private long windowStart;
        private int requests;

        private WindowCounter(long windowStart) {
            this.windowStart = windowStart;
        }

        private synchronized boolean tryAcquire(long now, int maxAttempts, long windowMillis) {
            if (now - windowStart >= windowMillis) {
                windowStart = now;
                requests = 0;
            }
            requests++;
            return requests <= maxAttempts;
        }
    }
}

