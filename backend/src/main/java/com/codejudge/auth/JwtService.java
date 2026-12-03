package com.codejudge.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;

@Service
public class JwtService {

    public static final String DEFAULT_DEV_SECRET =
            "dev-only-change-me-in-production-codejudge-secret-key-256bits-min";
    private static final String COMPOSE_PLACEHOLDER_SECRET =
            "change-me-in-production-32-chars-minimum-secret";

    private final SecretKey signingKey;
    private final long accessTtlMs;
    private final long refreshTtlMs;

    @Autowired
    public JwtService(
            @Value("${jwt.secret:" + DEFAULT_DEV_SECRET + "}") String secret,
            @Value("${jwt.access-ttl-ms:900000}") long accessTtlMs,
            @Value("${jwt.refresh-ttl-ms:604800000}") long refreshTtlMs,
            Environment environment
    ) {
        validateSecretForActiveProfiles(secret, environment);
        this.signingKey = Keys.hmacShaKeyFor(deriveKeyBytes(secret));
        this.accessTtlMs = accessTtlMs;
        this.refreshTtlMs = refreshTtlMs;
    }

    public static void validateSecretForActiveProfiles(String secret, Environment env) {
        if (env != null && env.acceptsProfiles(Profiles.of("prod"))) {
            if (secret == null
                    || secret.isBlank()
                    || DEFAULT_DEV_SECRET.equals(secret)
                    || COMPOSE_PLACEHOLDER_SECRET.equals(secret)
                    || secret.toLowerCase().contains("change-me")
                    || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
                throw new IllegalStateException(
                        "jwt.secret must be explicitly configured with a non-placeholder value of at least 32 bytes in prod profile");
            }
        }
    }

    private byte[] deriveKeyBytes(String secret) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return digest.digest(secret.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    public String generateAccessToken(User user) {
        return buildToken(user, accessTtlMs, "ACCESS");
    }

    public String generateRefreshToken(User user) {
        return buildToken(user, refreshTtlMs, "REFRESH");
    }

    private String buildToken(User user, long ttlMs, String tokenType) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + ttlMs);
        return Jwts.builder()
                .subject(user.getEmail())
                .claim("uid", user.getId())
                .claim("username", user.getUsername())
                .claim("displayName", user.getDisplayName())
                .claim("role", user.getRole())
                .claim("type", tokenType)
                .claim("ver", user.getTokenVersion())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    public Claims parseAndValidate(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isTokenValid(String token) {
        try {
            Claims claims = parseAndValidate(token);
            return claims.getExpiration() != null && claims.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    public long getRefreshTtlMs() {
        return refreshTtlMs;
    }
}
