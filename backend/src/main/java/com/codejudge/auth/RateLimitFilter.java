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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final long WINDOW_MS = 60_000L;
    private static final int MAX_TRACKED_KEYS = 2048;

    private final int maxRequestsPerMinute;
    private final int authMaxRequestsPerMinute;
    private final ConcurrentHashMap<String, ClientWindow> requestWindows = new ConcurrentHashMap<>();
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
        return uri == null || (!isSubmissionEndpoint(uri) && !isAuthEndpoint(uri) && !isLabJoinEndpoint(uri));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String uri = request.getRequestURI();
        boolean authOrJoinEndpoint = isAuthEndpoint(uri) || isLabJoinEndpoint(uri);
        String key = resolveClientKey(request, uri);
        int limit = authOrJoinEndpoint ? authMaxRequestsPerMinute : maxRequestsPerMinute;
        long now = System.currentTimeMillis();

        evictIfNeeded(now);

        ClientWindow window = requestWindows.computeIfAbsent(key, k -> new ClientWindow(now));

        long retryAfterSeconds = 0;
        window.lock.lock();
        try {
            window.lastSeenMs = now;
            while (!window.timestamps.isEmpty() && now - window.timestamps.peekFirst() >= WINDOW_MS) {
                window.timestamps.pollFirst();
            }
            if (window.timestamps.size() >= limit) {
                long oldest = window.timestamps.peekFirst() != null ? window.timestamps.peekFirst() : now;
                retryAfterSeconds = Math.max(1L, (WINDOW_MS - (now - oldest) + 999L) / 1000L);
            } else {
                window.timestamps.addLast(now);
            }
        } finally {
            window.lock.unlock();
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
            if (requestWindows.size() > MAX_TRACKED_KEYS) {
                int toRemove = requestWindows.size() - MAX_TRACKED_KEYS;
                List<Map.Entry<String, ClientWindow>> entries = new ArrayList<>(requestWindows.entrySet());
                entries.sort(Comparator.comparingLong(e -> e.getValue().lastSeenMs));
                for (int i = 0; i < toRemove && i < entries.size(); i++) {
                    Map.Entry<String, ClientWindow> oldest = entries.get(i);
                    requestWindows.remove(oldest.getKey(), oldest.getValue());
                }
            }
        }
    }

    void evictExpiredWindows(long now) {
        requestWindows.entrySet().removeIf(entry -> {
            ClientWindow window = entry.getValue();
            window.lock.lock();
            try {
                while (!window.timestamps.isEmpty() && now - window.timestamps.peekFirst() >= WINDOW_MS) {
                    window.timestamps.pollFirst();
                }
                return window.timestamps.isEmpty() && (now - window.lastSeenMs >= WINDOW_MS);
            } finally {
                window.lock.unlock();
            }
        });
    }

    private boolean isSubmissionEndpoint(String uri) {
        return "/api/submissions".equals(uri) || "/api/submissions/run".equals(uri);
    }

    private boolean isAuthEndpoint(String uri) {
        return "/api/auth/login".equals(uri)
                || "/api/auth/register".equals(uri)
                || "/api/auth/refresh".equals(uri);
    }

    private boolean isLabJoinEndpoint(String uri) {
        return uri.startsWith("/api/labs/") && uri.endsWith("/join");
    }

    private String resolveClientKey(HttpServletRequest request, String uri) {
        if (isAuthEndpoint(uri)) {
            return "auth:ip:" + request.getRemoteAddr();
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String prefix = isLabJoinEndpoint(uri) ? "join:" : "sub:";
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof User user) {
            return prefix + "user:" + user.getId();
        }
        return prefix + "ip:" + request.getRemoteAddr();
    }

    private static final class ClientWindow {
        private final ReentrantLock lock = new ReentrantLock();
        private final Deque<Long> timestamps = new ArrayDeque<>();
        private volatile long lastSeenMs;

        private ClientWindow(long lastSeenMs) {
            this.lastSeenMs = lastSeenMs;
        }
    }
}
