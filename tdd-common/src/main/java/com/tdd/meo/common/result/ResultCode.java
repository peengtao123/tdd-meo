package com.tdd.meo.common.result;

import lombok.Getter;

/**
 * 响应码枚举
 */
@Getter
public enum ResultCode {

    // 成功
    SUCCESS(200, "操作成功"),

    // 失败
    FAIL(500, "操作失败"),

    // 参数错误
    PARAM_ERROR(400, "参数错误"),

    // 未认证
    UNAUTHORIZED(401, "未认证或Token已过期"),

    // 无权限
    FORBIDDEN(403, "无权限访问"),

    // 资源不存在
    NOT_FOUND(404, "资源不存在"),

    // 请求方法不支持
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),

    // 业务异常
    BUSINESS_ERROR(600, "业务异常"),

    // 系统繁忙
    SYSTEM_BUSY(503, "系统繁忙,请稍后重试"),

    // Token相关
    TOKEN_INVALID(401, "Token无效"),
    TOKEN_EXPIRED(401, "Token已过期"),

    // 限流
    RATE_LIMIT(429, "请求过于频繁,请稍后重试");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
