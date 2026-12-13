package com.a02.boot.framework.protection.ratelimiter;

/**
 * 限流类型
 */
public enum LimitType {

    /**
     * 默认（按接口限流）
     */
    DEFAULT,

    /**
     * 按 IP 限流
     */
    IP,

    /**
     * 按用户限流
     */
    USER,

    /**
     * 自定义限流（通过 SpEL 表达式提取 Key）
     */
    CUSTOM
}
