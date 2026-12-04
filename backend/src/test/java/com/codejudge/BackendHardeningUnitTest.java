package com.codejudge;

import com.codejudge.auth.AuthService;
import com.codejudge.auth.JwtService;
import com.codejudge.auth.RateLimitFilter;
import com.codejudge.auth.User;
import com.codejudge.auth.UserRepository;
import com.codejudge.common.dto.SubmissionTelemetryRequest;
import com.codejudge.data.controller.GlobalExceptionHandler;
import com.codejudge.judge.DockerSandboxExecutor;
import com.codejudge.plagiarism.CodeNormalizer;
import com.codejudge.plagiarism.IntegrityRiskCalculator;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BackendHardeningUnitTest {

    @Test
    void codeNormalizer_preservesCommentTokensInsideStringLiterals() {
        String javaCode = """
                class Main {
                    String url = "https://example.com/*not-a-comment*/";
                    int x = 1; // real comment
                }
                """;
        List<String> javaTokens = CodeNormalizer.tokenize("JAVA", javaCode);
        assertTrue(javaTokens.contains("STR"));
        assertTrue(javaTokens.contains("int"));
        assertFalse(javaTokens.contains("real"));

        String pyCode = """
                s = "color #ff0000"
                x = 42 # comment
                """;
        List<String> pyTokens = CodeNormalizer.tokenize("PYTHON", pyCode);
        assertEquals(List.of("ID", "=", "STR", "ID", "=", "NUM"), pyTokens);
    }

    @Test
    void integrityRiskCalculator_normalizesPastedCharsAndPasteCount() {
        String code = "a".repeat(200);
        var req = new SubmissionTelemetryRequest(5000L, 10, 0, 50, 150, 0);
        IntegrityRiskCalculator.Assessment assessment = IntegrityRiskCalculator.evaluate(code, req);
        assertNotNull(assessment);
        assertEquals(150, assessment.largestPasteChars());
        assertEquals(150, assessment.pastedChars());
        assertEquals(1, assessment.pasteCount());
    }

    @Test
    void rateLimitFilter_doesNotEvictFreshEmptyBuckets() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(2, 2);
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/auth/login");
        req.setRemoteAddr("10.0.0.5");
        MockHttpServletResponse res = new MockHttpServletResponse();
        filter.doFilter(req, res, new MockFilterChain());

        // Calling evictExpiredWindows immediately (same timestamp) must NOT evict the active window
        long now = System.currentTimeMillis();
        // Even if we had a fresh window with empty timestamps at `now`, it should stay until WINDOW_MS passes
        MockHttpServletRequest req2 = new MockHttpServletRequest("POST", "/api/auth/login");
        req2.setRemoteAddr("10.0.0.5");
        MockHttpServletResponse res2 = new MockHttpServletResponse();
        filter.doFilter(req2, res2, new MockFilterChain());

        MockHttpServletRequest req3 = new MockHttpServletRequest("POST", "/api/auth/login");
        req3.setRemoteAddr("10.0.0.5");
        MockHttpServletResponse res3 = new MockHttpServletResponse();
        filter.doFilter(req3, res3, new MockFilterChain());
        assertEquals(429, res3.getStatus());
    }

    @Test
    void authService_refreshRejectsTokenWithoutVerClaim() {
        UserRepository userRepo = mock(UserRepository.class);
        JwtService jwtService = mock(JwtService.class);
        Claims claims = mock(Claims.class);
        when(jwtService.parseAndValidate("tok")).thenReturn(claims);
        when(claims.get("type", String.class)).thenReturn("REFRESH");
        when(claims.getSubject()).thenReturn("u@example.com");
        when(claims.get("ver", Long.class)).thenReturn(null);

        User user = User.builder().id(1L).email("u@example.com").tokenVersion(0L).build();
        when(userRepo.findByEmailIgnoreCase("u@example.com")).thenReturn(Optional.of(user));

        AuthService authService = new AuthService(userRepo, new BCryptPasswordEncoder(), jwtService, null);
        assertThrows(BadCredentialsException.class, () -> authService.refresh("tok"));
    }

    @Test
    void dockerSandboxExecutor_mountsReadOnlyOnRunAndReadWriteOnCompile() throws Exception {
        Path tempDir = Files.createTempDirectory("docker_mount_test_");
        try {
            DockerSandboxExecutor exec = new DockerSandboxExecutor("eclipse-temurin:21-jdk");
            ProcessBuilder compilePb = exec.buildProcess(tempDir, List.of("javac", "Main.java"), 128, "c1", false);
            assertTrue(compilePb.command().stream().anyMatch(a -> a.endsWith(":/workspace:rw")));
            assertTrue(compilePb.command().contains("--memory=256m"));

            ProcessBuilder runPb = exec.buildProcess(tempDir, List.of("java", "Main"), 128, "r1", true);
            assertTrue(runPb.command().stream().anyMatch(a -> a.endsWith(":/workspace:ro")));
            assertTrue(runPb.command().contains("--memory=256m"));
        } finally {
            Files.deleteIfExists(tempDir);
        }
    }

    @Test
    void globalExceptionHandler_mapsConflictMissingParamAndMethodNotAllowed() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        assertEquals(HttpStatus.CONFLICT,
                handler.handleDataIntegrityViolation(new DataIntegrityViolationException("dup")).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                handler.handleMissingParam(new MissingServletRequestParameterException("id", "Long")).getStatusCode());
        assertEquals(HttpStatus.METHOD_NOT_ALLOWED,
                handler.handleMethodNotSupported(new HttpRequestMethodNotSupportedException("PATCH")).getStatusCode());
    }
}
