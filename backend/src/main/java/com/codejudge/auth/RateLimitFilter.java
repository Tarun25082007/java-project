package com.codejudge.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final long WINDOW_MS = 60_000L;
    private static final int MAX_TRACKED_KEYS = 2048;

    private final int maxRequestsPerMinute;
    private final int authMaxRequestsPerMinute;
    private final ConcurrentHashMap<String, Deque<Long>> requestWindows = new ConcurrentHashMap<>();
    private final AtomicLong lastEvictionMs = new AtomicLong(System.currentTimeMillis());

    public RateLimitFilter(int maxRequestsPerMinute) {
        this(maxRequestsPerMinute, 15);
    }

    @Autowired
    public RateLimitFilter(
            @Value("${judge.rate-limit.per-minute:20}") int maxRequestsPerMinute,
            @Value("${app.auth.rate-limit.per-minute:15}") int authMaxRequestsPerMinute
    ) {
        this.maxRequestsPerMinute = Math.max(1, maxRequestsPerMinute);
        this.authMaxRequestsPerMinute = Math.max(1, authMaxRequestsPerMinute);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String uri = request.getRequestURI();
        return uri == null || (!isSubmissionEndpoint(uri) && !isAuthEndpoint(uri));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String uri = request.getRequestURI();
        boolean authEndpoint = isAuthEndpoint(uri);
        String key = resolveClientKey(request, authEndpoint);
        int limit = authEndpoint ? authMaxRequestsPerMinute : maxRequestsPerMinute;
        long now = System.currentTimeMillis();

        evictIfNeeded(now);

        Deque<Long> timestamps = requestWindows.computeIfAbsent(key, k -> new ArrayDeque<>());

        long retryAfterSeconds = 0;
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && now - timestamps.peekFirst() >= WINDOW_MS) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= limit) {
                long oldest = timestamps.peekFirst() != null ? timestamps.peekFirst() : now;
                retryAfterSeconds = Math.max(1L, (WINDOW_MS - (now - oldest) + 999L) / 1000L);
            } else {
                timestamps.addLast(now);
            }
        }

        if (retryAfterSeconds > 0) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"error\":\"Too Many Requests\",\"message\":\"Rate limit exceeded. Retry after " + retryAfterSeconds + "s.\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void evictIfNeeded(long now) {
        long last = lastEvictionMs.get();
        if ((now - last >= WINDOW_MS || requestWindows.size() > MAX_TRACKED_KEYS)
                && lastEvictionMs.compareAndSet(last, now)) {
            evictExpiredWindows(now);
        }
    }

    void evictExpiredWindows(long now) {
        requestWindows.entrySet().removeIf(entry -> {
            Deque<Long> deque = entry.getValue();
            synchronized (deque) {
                while (!deque.isEmpty() && now - deque.peekFirst() >= WINDOW_MS) {
                    deque.pollFirst();
                }
                return deque.isEmpty();
            }
        });
    }

    private boolean isSubmissionEndpoint(String uri) {
        return "/api/submissions".equals(uri) || "/api/submissions/run".equals(uri);
    }

    private boolean isAuthEndpoint(String uri) {
        return "/api/auth/login".equals(uri) || "/api/auth/register".equals(uri);
    }

    private String resolveClientKey(HttpServletRequest request, boolean authEndpoint) {
        if (authEndpoint) {
            return "auth:ip:" + request.getRemoteAddr();
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof User user) {
            return "sub:user:" + user.getId();
        }
        return "sub:ip:" + request.getRemoteAddr();
    }
}
