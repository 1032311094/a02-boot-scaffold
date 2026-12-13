package com.a02.boot.framework.common.constants;

/**
 * 缓存相关常量
 */
public class CacheConstants {

    /**
     * 全局 redis key
     */
    public static final String GLOBAL_REDIS_KEY = "global:";
    /**
     * 限流 redis key
     */
    public static final String RATE_LIMIT_KEY = GLOBAL_REDIS_KEY + "rate_limit:";
}
