package com.a02.boot.framework.web.desensitize.util;

/**
 * 脱敏工具类
 */
public final class DesensitizeUtils {

    private DesensitizeUtils() {
    }

    /**
     * 手机号脱敏：138****1234
     */
    public static String phone(String phone) {
        if (phone == null || phone.length() < 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    /**
     * 身份证号脱敏：110***********1234
     */
    public static String idCard(String idCard) {
        if (idCard == null || idCard.length() < 15) {
            return idCard;
        }
        return idCard.substring(0, 3) + "***********" + idCard.substring(idCard.length() - 4);
    }

    /**
     * 邮箱脱敏：t***@example.com
     */
    public static String email(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        int atIndex = email.indexOf("@");
        if (atIndex <= 1) {
            return email;
        }
        return email.charAt(0) + "***" + email.substring(atIndex);
    }

    /**
     * 银行卡号脱敏：6222 **** **** 1234
     */
    public static String bankCard(String bankCard) {
        if (bankCard == null || bankCard.length() < 8) {
            return bankCard;
        }
        return bankCard.substring(0, 4) + " **** **** " + bankCard.substring(bankCard.length() - 4);
    }

    /**
     * 姓名脱敏：张*、张*明
     */
    public static String name(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        if (name.length() == 1) {
            return name;
        }
        if (name.length() == 2) {
            return name.charAt(0) + "*";
        }
        return name.charAt(0) + "*".repeat(name.length() - 2) + name.charAt(name.length() - 1);
    }

    /**
     * 地址脱敏：保留前6位
     */
    public static String address(String address) {
        if (address == null || address.length() <= 6) {
            return address;
        }
        return address.substring(0, 6) + "****";
    }

    /**
     * 密码脱敏：固定返回 ******
     */
    public static String password() {
        return "******";
    }

    /**
     * 自定义脱敏
     *
     * @param value        原始值
     * @param prefixLength 前置保留长度
     * @param suffixLength 后置保留长度
     * @param maskChar     替换字符
     */
    public static String custom(String value, int prefixLength, int suffixLength, String maskChar) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        int length = value.length();
        if (prefixLength + suffixLength >= length) {
            return value;
        }

        String prefix = value.substring(0, prefixLength);
        String suffix = value.substring(length - suffixLength);
        int maskLength = length - prefixLength - suffixLength;

        return prefix + maskChar.repeat(maskLength) + suffix;
    }
}
