package com.a02.boot.framework.protection.idempotent;

import org.aspectj.lang.JoinPoint;

/**
 * 幂等 Key 解析器接口
 */
public interface IdempotentKeyResolver {

    /**
     * 解析生成幂等 Key
     */
    String resolve(JoinPoint joinPoint, Idempotent idempotent);
}
