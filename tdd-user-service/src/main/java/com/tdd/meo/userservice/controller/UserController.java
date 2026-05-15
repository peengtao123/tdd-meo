package com.tdd.meo.userservice.controller;

import com.tdd.meo.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户控制器(示例)
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    /**
     * 获取当前用户信息(从网关传递的 Header 中获取)
     */
    @GetMapping("/current")
    public Result<Map<String, Object>> getCurrentUser(
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader("X-Username") String username) {
        
        log.info("获取用户信息: userId={}, username={}", userId, username);
        
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("userId", userId);
        userInfo.put("username", username);
        userInfo.put("nickname", "测试用户");
        userInfo.put("email", "test@example.com");
        
        return Result.success(userInfo);
    }

    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getUserById(@PathVariable Long id) {
        log.info("查询用户详情: id={}", id);
        
        Map<String, Object> user = new HashMap<>();
        user.put("id", id);
        user.put("username", "user" + id);
        user.put("nickname", "用户" + id);
        
        return Result.success(user);
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("User Service is running");
    }
}
