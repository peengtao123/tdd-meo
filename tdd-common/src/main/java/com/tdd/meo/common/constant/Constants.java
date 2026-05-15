package com.tdd.meo.common.constant;

/**
 * 系统常量
 */
public class Constants {

    /**
     * Token Header 名称
     */
    public static final String TOKEN_HEADER = "Authorization";

    /**
     * Token 前缀
     */
    public static final String TOKEN_PREFIX = "Bearer ";

    /**
     * Redis Key 前缀 - Access Token
     */
    public static final String REDIS_TOKEN_KEY_PREFIX = "token:access:";

    /**
     * Redis Key 前缀 - Refresh Token
     */
    public static final String REDIS_REFRESH_TOKEN_KEY_PREFIX = "token:refresh:";

    /**
     * Redis Key 前缀 - Token 黑名单
     */
    public static final String REDIS_BLACKLIST_KEY_PREFIX = "token:blacklist:";

    /**
     * 用户信息 Request Attribute 名称
     */
    public static final String USER_INFO_ATTRIBUTE = "userInfo";

    /**
     * 默认分页大小
     */
    public static final int DEFAULT_PAGE_SIZE = 10;

    /**
     * 最大分页大小
     */
    public static final int MAX_PAGE_SIZE = 100;

    /**
     * 限流 Key 前缀
     */
    public static final String RATE_LIMIT_KEY_PREFIX = "rate:limit:";
}
