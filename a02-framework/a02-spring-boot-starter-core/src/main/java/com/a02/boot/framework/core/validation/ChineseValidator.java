package com.a02.boot.framework.core.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * 中文校验器
 */
public class ChineseValidator implements ConstraintValidator<Chinese, String> {

    /**
     * 中文正则（包含常用汉字）
     */
    private static final Pattern PATTERN = Pattern.compile("^[\\u4e00-\\u9fa5]+$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isEmpty()) {
            return true;
        }
        return PATTERN.matcher(value).matches();
    }
}
