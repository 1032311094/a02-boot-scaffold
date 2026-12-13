package com.a02.boot.framework.core.validation;

import com.a02.boot.framework.common.enums.BasicEnum;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 枚举值校验器
 * <p>
 * 支持 BasicEnum 接口的枚举校验
 * </p>
 */
public class InEnumValidator implements ConstraintValidator<InEnum, Serializable> {

    private Set<Serializable> allowedValues;

    @Override
    public void initialize(InEnum annotation) {
        BasicEnum<?, ?>[] enumConstants = annotation.value().getEnumConstants();
        allowedValues = Arrays.stream(enumConstants)
                .map(BasicEnum::getCode)
                .collect(Collectors.toSet());
    }

    @Override
    public boolean isValid(Serializable value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return allowedValues.contains(value);
    }
}
