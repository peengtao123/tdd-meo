package com.tdd.meo.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tdd.meo.auth.dto.LoginRequest;
import com.tdd.meo.auth.dto.LoginResponse;
import com.tdd.meo.auth.entity.User;
import com.tdd.meo.auth.mapper.UserMapper;
import com.tdd.meo.common.constant.Constants;
import com.tdd.meo.common.exception.BusinessException;
import com.tdd.meo.common.result.ResultCode;
import com.tdd.meo.common.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 认证服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final StringRedisTemplate redisTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 用户登录
     *
     * @param request 登录请求
     * @return 登录响应(包含 Token)
     */
    public LoginResponse login(LoginRequest request) {
        // 1. 查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }

        // 2. 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }

        // 3. 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.FORBIDDEN, "用户已被禁用");
        }

        // 4. 生成 Token
        String accessToken = JwtUtil.generateAccessToken(user.getId(), user.getUsername());
        String refreshToken = JwtUtil.generateRefreshToken(user.getId(), user.getUsername());

        // 5. 将 Token 存入 Redis (设置过期时间)
        String accessKey = Constants.REDIS_TOKEN_KEY_PREFIX + user.getId();
        String refreshKey = Constants.REDIS_REFRESH_TOKEN_KEY_PREFIX + user.getId();
        
        redisTemplate.opsForValue().set(accessKey, accessToken, 2, TimeUnit.HOURS);
        redisTemplate.opsForValue().set(refreshKey, refreshToken, 7, TimeUnit.DAYS);

        log.info("用户登录成功: userId={}, username={}", user.getId(), user.getUsername());

        // 6. 返回登录响应
        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(7200L)
                .userId(user.getId())
                .username(user.getUsername())
                .build();
    }

    /**
     * 刷新 Token
     *
     * @param refreshToken 刷新 Token
     * @return 新的 Access Token
     */
    public String refreshToken(String refreshToken) {
        // 1. 验证 Refresh Token
        if (!JwtUtil.validateToken(refreshToken)) {
            throw new BusinessException(ResultCode.TOKEN_INVALID, "Refresh Token 无效");
        }

        // 2. 获取用户信息
        Long userId = JwtUtil.getUserIdFromToken(refreshToken);
        String username = JwtUtil.getUsernameFromToken(refreshToken);

        // 3. 验证 Redis 中的 Refresh Token
        String refreshKey = Constants.REDIS_REFRESH_TOKEN_KEY_PREFIX + userId;
        String storedRefreshToken = redisTemplate.opsForValue().get(refreshKey);
        
        if (storedRefreshToken == null || !storedRefreshToken.equals(refreshToken)) {
            throw new BusinessException(ResultCode.TOKEN_INVALID, "Refresh Token 已失效");
        }

        // 4. 生成新的 Access Token
        String newAccessToken = JwtUtil.generateAccessToken(userId, username);

        // 5. 更新 Redis 中的 Access Token
        String accessKey = Constants.REDIS_TOKEN_KEY_PREFIX + userId;
        redisTemplate.opsForValue().set(accessKey, newAccessToken, 2, TimeUnit.HOURS);

        log.info("Token 刷新成功: userId={}", userId);

        return newAccessToken;
    }

    /**
     * 用户登出
     *
     * @param userId 用户ID
     */
    public void logout(Long userId) {
        // 1. 从 Redis 中删除 Token
        String accessKey = Constants.REDIS_TOKEN_KEY_PREFIX + userId;
        String refreshKey = Constants.REDIS_REFRESH_TOKEN_KEY_PREFIX + userId;
        
        redisTemplate.delete(accessKey);
        redisTemplate.delete(refreshKey);

        // 2. 将 Token 加入黑名单(防止 Token 重用)
        String blacklistKey = Constants.REDIS_BLACKLIST_KEY_PREFIX + userId;
        redisTemplate.opsForValue().set(blacklistKey, "1", 2, TimeUnit.HOURS);

        log.info("用户登出成功: userId={}", userId);
    }

    /**
     * 验证 Token 是否在黑名单中
     *
     * @param userId 用户ID
     * @return 是否在黑名单中
     */
    public boolean isTokenBlacklisted(Long userId) {
        String blacklistKey = Constants.REDIS_BLACKLIST_KEY_PREFIX + userId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(blacklistKey));
    }
}
