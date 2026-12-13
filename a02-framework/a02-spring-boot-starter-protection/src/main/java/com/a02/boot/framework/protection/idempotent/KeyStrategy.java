package com.a02.boot.framework.protection.idempotent;

/**
 * 幂等 Key 生成策略
 */
public enum KeyStrategy {

    /**
     * 基于请求参数生成 Key
     */
    PARAM,

    /**
     * 基于用户 + 请求参数生成 Key
     */
    USER_PARAM,

    /**
     * 基于用户 + 请求路径生成 Key
     */
    USER_URL,

    /**
     * 基于 Token 生成 Key
     */
    TOKEN,

    /**
     * 基于 SpEL 表达式生成 Key
     */
    EXPRESSION
}
