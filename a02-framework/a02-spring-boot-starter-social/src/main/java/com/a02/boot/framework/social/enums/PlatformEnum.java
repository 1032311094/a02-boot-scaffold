package com.a02.boot.framework.social.enums;

import com.a02.boot.framework.common.enums.BasicEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 平台枚举
 */
@Getter
@AllArgsConstructor
public enum PlatformEnum implements BasicEnum<String, PlatformEnum> {

    WECHAT_MP("wechat_mp", "微信公众平台");

    private final String code;
    private final String desc;

    public static PlatformEnum of(String code) {
        for (PlatformEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return WECHAT_MP;
    }
}
