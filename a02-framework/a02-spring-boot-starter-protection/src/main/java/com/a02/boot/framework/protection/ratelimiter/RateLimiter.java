package com.a02.boot.framework.protection.ratelimiter;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 接口限流注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Repeatable(RateLimiters.class)
public @interface RateLimiter {

    /**
     * 限流 Key 前缀
     */
    String prefix() default "rate_limiter";

    /**
     * 限流时间窗口内最大请求数
     */
    int count() default 100;

    /**
     * 限流时间窗口
     */
    int time() default 60;

    /**
     * 时间单位
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 限流类型
     */
    LimitType limitType() default LimitType.DEFAULT;

    /**
     * 自定义限流 Key（SpEL 表达式）
     * <p>
     * 仅当 limitType = CUSTOM 时生效
     * <p>
     * 示例：
     * <ul>
     *   <li>#req.openid - 从参数 req 中获取 openid 字段</li>
     *   <li>#userId - 直接获取参数 userId</li>
     *   <li>#req.channelCode + ':' + #req.openid - 组合多个字段</li>
     * </ul>
     */
    String key() default "";

    /**
     * 限流提示消息
     */
    String message() default "请求过于频繁，请稍后再试";
}
