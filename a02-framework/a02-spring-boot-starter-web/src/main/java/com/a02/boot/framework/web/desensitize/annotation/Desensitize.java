package com.a02.boot.framework.web.desensitize.annotation;

import com.a02.boot.framework.web.desensitize.enums.DesensitizeType;
import com.a02.boot.framework.web.desensitize.serializer.DesensitizeSerializer;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 数据脱敏注解
 * <p>
 * 在实体类字段上使用，返回给前端时自动脱敏
 * </p>
 *
 * @example <pre>
 * &#64;Desensitize(type = DesensitizeType.PHONE)
 * private String phone;
 *
 * &#64;Desensitize(type = DesensitizeType.ID_CARD)
 * private String idCard;
 * </pre>
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside
@JsonSerialize(using = DesensitizeSerializer.class)
public @interface Desensitize {

    /**
     * 脱敏类型
     */
    DesensitizeType type();

    /**
     * 前置保留长度（仅 CUSTOM 类型有效）
     */
    int prefixLength() default 0;

    /**
     * 后置保留长度（仅 CUSTOM 类型有效）
     */
    int suffixLength() default 0;

    /**
     * 替换字符
     */
    String maskChar() default "*";
}
