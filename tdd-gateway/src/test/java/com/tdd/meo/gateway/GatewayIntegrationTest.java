package com.tdd.meo.gateway;

import com.tdd.meo.common.constant.Constants;
import com.tdd.meo.common.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

/**
 * Gateway 集成测试
 * 测试完整的 HTTP 请求流程
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DisplayName("网关集成测试")
class GatewayIntegrationTest {

    @LocalServerPort
    private int port;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        // 手动创建 WebTestClient，绑定到随机端口
        webTestClient = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    @Test
    @DisplayName("集成测试 - 登录接口应该可访问")
    void testLoginEndpoint_Accessible() {
        // Given: 准备登录请求数据
        String loginBody = "{\"username\":\"admin\",\"password\":\"123456\"}";

        // When & Then: 发送登录请求（对应 test.http 第 1 个请求）
        webTestClient.post()
                .uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(loginBody)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.message").isEqualTo("登录成功")
                .jsonPath("$.data.accessToken").exists()
                .jsonPath("$.data.refreshToken").exists()
                .jsonPath("$.data.tokenType").isEqualTo("Bearer");
    }

    @Test
    @DisplayName("集成测试 - 无 Token 访问受保护资源应该返回 401")
    void testProtectedResource_NoToken_ShouldReturn401() {
        // When & Then: 不带 Token 访问（对应 test.http 第 2 个请求的场景）
        webTestClient.get()
                .uri("/aaa/hello")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    @DisplayName("集成测试 - 有效 Token 访问受保护资源应该成功")
    void testProtectedResource_ValidToken_ShouldSuccess() {
        // Given: 生成有效 Token
        String token = JwtUtil.generateAccessToken(1L, "admin");

        // When & Then: 带 Token 访问受保护资源
        webTestClient.get()
                .uri("/aaa/hello")
                .header(Constants.TOKEN_HEADER, Constants.TOKEN_PREFIX + token)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    @DisplayName("集成测试 - 健康检查接口应该可访问")
    void testHealthEndpoint_Accessible() {
        // When & Then: 访问健康检查端点
        webTestClient.get()
                .uri("/actuator/health")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    @DisplayName("集成测试 - Token 刷新接口应该可访问")
    void testRefreshTokenEndpoint_Accessible() {
        // Given: 准备刷新 Token 的请求体
        String refreshToken = JwtUtil.generateRefreshToken(1L, "admin");
        String refreshBody = "{\"refreshToken\":\"" + refreshToken + "\"}";

        // When & Then: 发送刷新 Token 请求
        webTestClient.post()
                .uri("/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(refreshBody)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    @DisplayName("集成测试 - 登出接口应该可访问")
    void testLogoutEndpoint_Accessible() {
        // Given: 准备 Token
        String token = JwtUtil.generateAccessToken(1L, "admin");

        // When & Then: 发送登出请求
        webTestClient.post()
                .uri("/auth/logout")
                .header(Constants.TOKEN_HEADER, Constants.TOKEN_PREFIX + token)
                .exchange()
                .expectStatus().isOk();
    }
}