package com.a02.boot.framework.core.validation;


import cn.hutool.core.util.ReUtil;
import cn.hutool.http.HtmlUtil;
import io.micrometer.common.util.StringUtils;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * XSS 校验器
 */
public class XssValidator implements ConstraintValidator<Xss, String> {

    /**
     * 校验字符串是否包含 HTML 标签。
     *
     * @param value                      待校验值
     * @param context) 校验上下文
     * @return true 校验通过 false 包含 HTML 标签
     */
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (StringUtils.isBlank(value)) {
            return true;
        }
        return !ReUtil.contains(HtmlUtil.RE_HTML_MARK, value);
    }
}
