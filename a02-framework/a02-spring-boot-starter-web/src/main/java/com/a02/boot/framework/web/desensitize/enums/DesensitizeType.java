package com.a02.boot.framework.web.desensitize.enums;

/**
 * 脱敏类型枚举
 */
public enum DesensitizeType {

    /**
     * 手机号：138****1234
     */
    PHONE,

    /**
     * 身份证号：110***********1234
     */
    ID_CARD,

    /**
     * 邮箱：t***@example.com
     */
    EMAIL,

    /**
     * 银行卡号：6222 **** **** 1234
     */
    BANK_CARD,

    /**
     * 姓名：张*
     */
    NAME,

    /**
     * 地址：北京市朝阳区****
     */
    ADDRESS,

    /**
     * 密码：全部替换为 ******
     */
    PASSWORD,

    /**
     * 自定义：根据 prefixLength 和 suffixLength 脱敏
     */
    CUSTOM
}
