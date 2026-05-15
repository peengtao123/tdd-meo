package com.tdd.meo.auth.controller;

import com.tdd.meo.auth.dto.LoginRequest;
import com.tdd.meo.auth.dto.LoginResponse;
import com.tdd.meo.auth.service.AuthService;
import com.tdd.meo.common.result.Result;
import com.tdd.meo.common.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 用户登录
     *
     * @param request 登录请求
     * @return 登录响应(包含 Token)
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return Result.success("登录成功", response);
    }

    /**
     * 刷新 Token
     *
     * @param refreshToken 刷新 Token
     * @return 新的 Access Token
     */
    @PostMapping("/refresh")
    public Result<String> refreshToken(@RequestParam String refreshToken) {
        String newAccessToken = authService.refreshToken(refreshToken);
        return Result.success("Token 刷新成功", newAccessToken);
    }

    /**
     * 用户登出
     *
     * @param token Authorization Header
     * @return 登出结果
     */
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("Authorization") String token) {
        // 提取用户ID
        String actualToken = token.replace("Bearer ", "");
        Long userId = JwtUtil.getUserIdFromToken(actualToken);
        
        authService.logout(userId);
        return Result.success("登出成功", null);
    }

    /**
     * 验证 Token 是否有效
     *
     * @param token Authorization Header
     * @return 验证结果
     */
    @GetMapping("/validate")
    public Result<Boolean> validateToken(@RequestHeader("Authorization") String token) {
        String actualToken = token.replace("Bearer ", "");
        boolean isValid = JwtUtil.validateToken(actualToken);
        return Result.success(isValid);
    }
}
