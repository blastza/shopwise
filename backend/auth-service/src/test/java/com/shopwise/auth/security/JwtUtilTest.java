package com.shopwise.auth.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class JwtUtilTest {

    private JwtUtil jwtUtil;

    private static final String SECRET =
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

    private static final long EXPIRATION = 86400000L;

    private static final String EMAIL = "test@shopwise.com";
    private static final String ROLE = "CUSTOMER";
    private static final String USER_ID =
            "550e8400-e29b-41d4-a716-446655440000";

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil(SECRET, EXPIRATION);
    }

    @Test
    @DisplayName("Should generate a non-null token")
    void shouldGenerateToken() {
        String token = jwtUtil.generateToken(EMAIL, ROLE, USER_ID);

        assertThat(token).isNotNull().isNotEmpty();
    }

    @Test
    @DisplayName("Should extract correct email from token")
    void shouldExtractEmail() {
        String token = jwtUtil.generateToken(EMAIL, ROLE, USER_ID);

        String extracted = jwtUtil.extractEmail(token);

        assertThat(extracted).isEqualTo(EMAIL);
    }

    @Test
    @DisplayName("Should extract correct role from token")
    void shouldExtractRole() {
        String token = jwtUtil.generateToken(EMAIL, ROLE, USER_ID);

        String role = jwtUtil.extractRole(token);

        assertThat(role).isEqualTo(ROLE);
    }

    @Test
    @DisplayName("Should extract correct user ID from token")
    void shouldExtractUserId() {
        String token = jwtUtil.generateToken(EMAIL, ROLE, USER_ID);

        String extracted = jwtUtil.extractUserId(token);

        assertThat(extracted).isEqualTo(USER_ID);
    }

    @Test
    @DisplayName("Should return true for a valid token")
    void shouldValidateValidToken() {
        String token = jwtUtil.generateToken(EMAIL, ROLE, USER_ID);

        boolean isValid = jwtUtil.isTokenValid(token);

        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("Should return false for a tampered token")
    void shouldRejectTamperedToken() {
        String token = jwtUtil.generateToken(EMAIL, ROLE, USER_ID);
        String tampered = token + "tampered";

        boolean isValid = jwtUtil.isTokenValid(tampered);

        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Should return false for an expired token")
    void shouldRejectExpiredToken() {
        JwtUtil shortLivedJwt = new JwtUtil(SECRET, 1L);

        String token = shortLivedJwt.generateToken(EMAIL, ROLE, USER_ID);

        try {
            Thread.sleep(20);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }

        boolean isValid = shortLivedJwt.isTokenValid(token);

        assertThat(isValid).isFalse();
    }
}