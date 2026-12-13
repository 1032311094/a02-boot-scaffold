package com.a02.boot.framework.common.domain;

import com.a02.boot.framework.common.enums.ResponseEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 统一响应体：所有 Controller 接口返回 {@code code}、{@code message}、{@code data}、{@code timestamp} 四个字段。
 *
 * <p>{@code code} 沿用 HTTP 状态码语义（200 成功、400 参数错误、401 未授权、403 禁止访问、404 不存在、500 服务异常），
 * 取值见 {@link ResponseEnum}；但 HTTP 状态码恒为 200，调用方应据 {@code code} 判断成败。失败时 {@code data} 为
 * {@code null}，{@code message} 为可直接提示给用户的文案。</p>
 *
 * <p>通过 {@link #success()}、{@link #success(Object)}、{@link #failed(ResponseEnum)} 等静态方法构造，不要直接 {@code new}。</p>
 *
 * @param <T> 业务数据类型，无数据时可用 {@code Void}
 */
@Data
@NoArgsConstructor
public class ApiResponse<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 业务状态码，沿用 HTTP 状态码语义 */
    private int code;

    /** 提示消息：成功为“操作成功”，失败为可直接展示给用户的错误原因 */
    private String message;

    /** 业务数据，失败响应中为 null */
    private T data;

    /** 响应生成时间（毫秒），由构造方法填充 */
    private Long timestamp;

    /**
     * 无数据的成功响应，等价于 {@code success(null)}。
     *
     * @param <T> 业务数据类型
     * @return 成功响应，code 为 200
     */
    public static <T> ApiResponse<T> success() {
        return ApiResponse.success(null);
    }

    /**
     * 携带业务数据的成功响应。
     *
     * @param data 业务数据，可为 null
     * @param <T>  业务数据类型
     * @return 成功响应，code 为 200
     */
    public static <T> ApiResponse<T> success(T data) {
        return restResult(data, ResponseEnum.SUCCESS.getCode(), ResponseEnum.SUCCESS.getMessage());
    }

    /**
     * 仅指定提示消息的失败响应，错误码固定为 403；需其他错误码用 {@link #failed(Integer, String)}。
     *
     * @param message 错误提示
     * @param <T>     业务数据类型
     * @return 失败响应，data 为 null
     */
    public static <T> ApiResponse<T> failed(String message) {
        return failed(ResponseEnum.FORBIDDEN.getCode(), message);
    }

    /**
     * 未登录响应，code 与 message 取自 {@link ResponseEnum#UNAUTHORIZED}。
     *
     * @param <T> 业务数据类型
     * @return code 为 401 的失败响应
     */
    public static <T> ApiResponse<T> unauthorized() {
        return failed(ResponseEnum.UNAUTHORIZED);
    }

    /**
     * 无权限响应，code 与 message 取自 {@link ResponseEnum#FORBIDDEN}。
     *
     * @param <T> 业务数据类型
     * @return code 为 403 的失败响应
     */
    public static <T> ApiResponse<T> forbidden() {
        return failed(ResponseEnum.FORBIDDEN);
    }

    /**
     * 按错误码枚举构造失败响应。
     *
     * @param responseEnum 错误码枚举，同时提供 code 与 message
     * @param <T>          业务数据类型
     * @return 失败响应，data 为 null
     */
    public static <T> ApiResponse<T> failed(ResponseEnum responseEnum) {
        return failed(responseEnum.getCode(), responseEnum.getMessage());
    }

    /**
     * 按自定义错误码与消息构造失败响应。
     *
     * @param code    错误码，沿用 HTTP 状态码语义
     * @param message 错误提示，应让调用方无需看日志即可理解失败原因
     * @param <T>     业务数据类型
     * @return 失败响应，data 为 null
     * @throws NullPointerException {@code code} 为 null 时拆箱抛出
     */
    public static <T> ApiResponse<T> failed(Integer code, String message) {
        return restResult(null, code, message);
    }

    /**
     * 统一构造入口：填充字段并写入当前毫秒时间戳。
     *
     * @param data    业务数据，可为 null
     * @param code    业务状态码
     * @param message 提示消息
     * @param <T>     业务数据类型
     * @return 填充完成的响应对象
     */
    public static <T> ApiResponse<T> restResult(T data, int code, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setCode(code);
        response.setMessage(message);
        response.setData(data);
        response.setTimestamp(System.currentTimeMillis());
        return response;
    }
}
