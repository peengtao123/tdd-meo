package com.tdd.meo.common.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JwtUtil 单元测试
 * 测试 JWT 工具类的各项功能
 */
@DisplayName("JWT 工具类测试")
class JwtUtilTest {

    private static final Long TEST_USER_ID = 1L;
    private static final String TEST_USERNAME = "admin";

    @Test
    @DisplayName("测试生成 Access Token")
    void testGenerateAccessToken() {
        // When
        String token = JwtUtil.generateAccessToken(TEST_USER_ID, TEST_USERNAME);

        // Then
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    @DisplayName("测试生成 Refresh Token")
    void testGenerateRefreshToken() {
        // When
        String token = JwtUtil.generateRefreshToken(TEST_USER_ID, TEST_USERNAME);

        // Then
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    @DisplayName("测试验证有效 Token")
    void testValidateValidToken() {
        // Given
        String token = JwtUtil.generateAccessToken(TEST_USER_ID, TEST_USERNAME);

        // When
        boolean isValid = JwtUtil.validateToken(token);

        // Then
        assertTrue(isValid);
    }

    @Test
    @DisplayName("测试验证无效 Token")
    void testValidateInvalidToken() {
        // Given
        String invalidToken = "invalid.token.string";

        // When
        boolean isValid = JwtUtil.validateToken(invalidToken);

        // Then
        assertFalse(isValid);
    }

    @Test
    @DisplayName("测试从 Token 中获取用户 ID")
    void testGetUserIdFromToken() {
        // Given
        String token = JwtUtil.generateAccessToken(TEST_USER_ID, TEST_USERNAME);

        // When
        Long userId = JwtUtil.getUserIdFromToken(token);

        // Then
        assertEquals(TEST_USER_ID, userId);
    }

    @Test
    @DisplayName("测试从 Token 中获取用户名")
    void testGetUsernameFromToken() {
        // Given
        String token = JwtUtil.generateAccessToken(TEST_USER_ID, TEST_USERNAME);

        // When
        String username = JwtUtil.getUsernameFromToken(token);

        // Then
        assertEquals(TEST_USERNAME, username);
    }

    @Test
    @DisplayName("测试从无效 Token 中获取用户信息应返回 null")
    void testGetUserInfoFromInvalidToken() {
        // Given
        String invalidToken = "invalid.token";

        // When & Then
        assertNull(JwtUtil.getUserIdFromToken(invalidToken));
        assertNull(JwtUtil.getUsernameFromToken(invalidToken));
    }

    @Test
    @DisplayName("测试 Token 包含正确的用户信息")
    void testTokenContainsCorrectUserInfo() {
        // Given
        Long userId = 123L;
        String username = "testuser";
        String token = JwtUtil.generateAccessToken(userId, username);

        // When
        Long extractedUserId = JwtUtil.getUserIdFromToken(token);
        String extractedUsername = JwtUtil.getUsernameFromToken(token);

        // Then
        assertEquals(userId, extractedUserId);
        assertEquals(username, extractedUsername);
    }

    @Test
    @DisplayName("测试生成的 Token 可以被验证")
    void testGeneratedTokenIsValid() {
        // Given
        String token = JwtUtil.generateAccessToken(TEST_USER_ID, TEST_USERNAME);

        // When & Then
        assertDoesNotThrow(() -> {
            assertTrue(JwtUtil.validateToken(token));
            assertNotNull(JwtUtil.getUserIdFromToken(token));
            assertNotNull(JwtUtil.getUsernameFromToken(token));
        });
    }
}
