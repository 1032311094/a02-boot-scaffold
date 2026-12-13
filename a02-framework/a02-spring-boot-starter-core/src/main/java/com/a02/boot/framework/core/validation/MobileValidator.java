package com.a02.boot.framework.core.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * 手机号校验器
 */
public class MobileValidator implements ConstraintValidator<Mobile, String> {

    /**
     * 中国大陆手机号正则
     * 1开头，第二位3-9，后面9位数字
     */
    private static final Pattern PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // 空值不校验，交给 @NotBlank 处理
        if (value == null || value.isEmpty()) {
            return true;
        }
        return PATTERN.matcher(value).matches();
    }
}
