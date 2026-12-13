package com.a02.boot.framework.protection.idempotent;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 幂等性注解
 * <p>
 * 标注此注解的接口在指定时间内只能执行一次
 * </p>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {

    /**
     * 幂等 Key 前缀
     */
    String prefix() default "idempotent";

    /**
     * 幂等 Key 生成策略
     */
    KeyStrategy keyStrategy() default KeyStrategy.PARAM;

    /**
     * SpEL 表达式（当 keyStrategy = EXPRESSION 时生效）
     */
    String expression() default "";

    /**
     * 过期时间
     */
    long timeout() default 5;

    /**
     * 时间单位
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 重复提交时的提示消息
     */
    String message() default "请勿重复提交";
}
