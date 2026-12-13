package com.a02.boot.framework.protection.ratelimiter;

import java.lang.annotation.*;

/**
 * 多重限流注解
 * <p>
 * 用于在同一个方法上应用多个限流规则
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimiters {

    RateLimiter[] value();
}
