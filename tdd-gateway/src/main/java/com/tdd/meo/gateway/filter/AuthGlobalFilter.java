package com.tdd.meo.gateway.filter;

import com.tdd.meo.common.constant.Constants;
import com.tdd.meo.common.result.Result;
import com.tdd.meo.common.result.ResultCode;
import com.tdd.meo.common.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Nonnull;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * 全局认证过滤器 - JWT 验证
 */
@Slf4j
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 白名单路径(不需要认证)
     */
    private static final List<String> WHITE_LIST = Arrays.asList(
            "/auth/login",
            "/auth/refresh","/user/list",
            "/actuator/health"
    );

    @Override
    public @Nonnull Mono<Void> filter(@Nonnull ServerWebExchange exchange, @Nonnull GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 1. 检查是否在白名单中
        if (isWhiteList(path)) {
            log.debug("白名单路径,直接放行: {}", path);
            return chain.filter(exchange);
        }

        // 2. 获取 Token
        String token = request.getHeaders().getFirst(Constants.TOKEN_HEADER);
        
        if (token == null || !token.startsWith(Constants.TOKEN_PREFIX)) {
            log.warn("请求未携带有效 Token: {}", path);
            return unauthorizedResponse(exchange, "未认证或Token已过期");
        }

        // 3. 提取实际 Token
        String actualToken = token.replace(Constants.TOKEN_PREFIX, "");

        // 4. 验证 Token
        if (!JwtUtil.validateToken(actualToken)) {
            log.warn("Token 无效或已过期: {}", path);
            return unauthorizedResponse(exchange, "Token无效或已过期");
        }

        // 5. 将用户信息添加到请求头,传递给下游服务
        Long userId = JwtUtil.getUserIdFromToken(actualToken);
        String username = JwtUtil.getUsernameFromToken(actualToken);
        
        ServerHttpRequest modifiedRequest = request.mutate()
                .header("X-User-Id", String.valueOf(userId))
                .header("X-Username", username)
                .build();

        log.debug("Token 验证通过: userId={}, username={}, path={}", userId, username, path);

        return chain.filter(exchange.mutate().request(modifiedRequest).build());
    }

    /**
     * 检查路径是否在白名单中
     */
    private boolean isWhiteList(String path) {
        return WHITE_LIST.stream().anyMatch(path::startsWith);
    }

    /**
     * 返回未认证响应
     */
    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Result<Void> result = Result.fail(ResultCode.UNAUTHORIZED.getCode(), message);
        try {
            String body = objectMapper.writeValueAsString(result);
            DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
            return response.writeWith(Mono.just(buffer));
        } catch (Exception e) {
            log.error("序列化响应失败", e);
            return response.setComplete();
        }
    }

    @Override
    public int getOrder() {
        return -100; // 高优先级
    }
}
