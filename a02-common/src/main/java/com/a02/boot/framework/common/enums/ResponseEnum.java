package com.a02.boot.framework.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * API 返回码枚举：code 沿用 HTTP 状态码语义，message 为可直接提示给用户的文案。
 *
 * <p>供 {@code ApiResponse}、{@code BizException} 使用，只决定响应体内容，不影响 HTTP 响应状态码（恒为 200）；
 * 按 code 反查枚举用 {@code BasicEnum.fromValue(code, ResponseEnum.class)}。</p>
 */
@Getter
@AllArgsConstructor
public enum ResponseEnum implements BasicEnum<Integer, ResponseEnum> {
    // 成功
    SUCCESS(200, "操作成功"),

    /** 通用业务失败；与 INTERNAL_SERVER_ERROR 同为 500，区别在于语义：前者业务失败，后者系统异常 */
    FAILED(500, "操作失败"),

    // 客户端错误 4xx
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权访问"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    CONFLICT(409, "资源冲突"),
    TO_MANY_REQUESTS(429, "操作频繁，请稍后再试"),

    // 服务器错误 5xx
    INTERNAL_SERVER_ERROR(500, "系统繁忙，请稍后再试"),
    BAD_GATEWAY(502, "网关错误"),
    SERVICE_UNAVAILABLE(503, "服务不可用"),
    GATEWAY_TIMEOUT(504, "网关超时"),
    ;

    /** 状态码 */
    private final Integer code;

    /** 提示消息，可直接展示给用户 */
    private final String message;
}
