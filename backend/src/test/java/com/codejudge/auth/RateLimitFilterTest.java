package com.codejudge.auth;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RateLimitFilterTest {

    @Test
    void rateLimit_allowsUpToLimitAndReturns429Afterwards() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(2);
        FilterChain chain = mock(FilterChain.class);

        for (int i = 0; i < 2; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/submissions");
            req.setRemoteAddr("10.0.0.1");
            MockHttpServletResponse res = new MockHttpServletResponse();
            filter.doFilter(req, res, chain);
            assertEquals(200, res.getStatus());
        }

        MockHttpServletRequest blockedReq = new MockHttpServletRequest("POST", "/api/submissions");
        blockedReq.setRemoteAddr("10.0.0.1");
        MockHttpServletResponse blockedRes = new MockHttpServletResponse();
        filter.doFilter(blockedReq, blockedRes, chain);

        assertEquals(429, blockedRes.getStatus());
        assertNotNull(blockedRes.getHeader("Retry-After"));
        verify(chain, times(2)).doFilter(any(), any());
    }

    @Test
    void labJoinRateLimitDoesNotConsumeSubmissionRateLimitBucket() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(2, 2);
        FilterChain chain = mock(FilterChain.class);
        User user = User.builder()
                .id(42L)
                .username("student42")
                .email("student42@example.com")
                .passwordHash("hash")
                .displayName("Student 42")
                .role("STUDENT")
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, List.of())
        );

        try {
            for (int i = 0; i < 2; i++) {
                MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/submissions/run");
                req.setRemoteAddr("10.0.0.2");
                MockHttpServletResponse res = new MockHttpServletResponse();
                filter.doFilter(req, res, chain);
                assertEquals(200, res.getStatus());
            }

            MockHttpServletRequest blockedSub = new MockHttpServletRequest("POST", "/api/submissions/run");
            blockedSub.setRemoteAddr("10.0.0.2");
            MockHttpServletResponse blockedSubRes = new MockHttpServletResponse();
            filter.doFilter(blockedSub, blockedSubRes, chain);
            assertEquals(429, blockedSubRes.getStatus());

            MockHttpServletRequest joinReq = new MockHttpServletRequest("POST", "/api/labs/1/join");
            joinReq.setRemoteAddr("10.0.0.2");
            MockHttpServletResponse joinRes = new MockHttpServletResponse();
            filter.doFilter(joinReq, joinRes, chain);
            assertEquals(200, joinRes.getStatus());

            verify(chain, times(3)).doFilter(any(), any());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void loginFailureRateLimit_blocksAfterMaxFailedAttempts() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(20, 15, 2);
        FilterChain failingChain = (req, res) -> ((MockHttpServletResponse) res).setStatus(403);

        for (int i = 0; i < 2; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/auth/login");
            req.setRemoteAddr("10.0.0.9");
            MockHttpServletResponse res = new MockHttpServletResponse();
            filter.doFilter(req, res, failingChain);
            assertEquals(403, res.getStatus());
        }

        MockHttpServletRequest blockedReq = new MockHttpServletRequest("POST", "/api/auth/google");
        blockedReq.setRemoteAddr("10.0.0.9");
        MockHttpServletResponse blockedRes = new MockHttpServletResponse();
        filter.doFilter(blockedReq, blockedRes, failingChain);

        assertEquals(429, blockedRes.getStatus());
        assertNotNull(blockedRes.getHeader("Retry-After"));
    }
}
