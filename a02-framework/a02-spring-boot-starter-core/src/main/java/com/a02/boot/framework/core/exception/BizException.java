package com.a02.boot.framework.core.exception;

import lombok.Getter;

import java.io.Serial;

/**
 * 业务异常：业务规则不满足时主动抛出，携带错误码与可返回给用户的提示文案。
 *
 * <p>{@code message} 会原样返回给调用方，不要拼接 SQL、表名等内部细节。由全局异常处理器转为
 * {@code ApiResponse}，HTTP 状态码仍为 200；继承 {@link RuntimeException}，无需声明 throws，
 * 在 {@code @Transactional} 中抛出默认回滚。</p>
 */
@Getter
public class BizException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 业务错误码，作为响应体的 code；默认 500 */
    private final Integer code;

    /**
     * 使用默认错误码 500 构造。
     *
     * @param message 提示文案
     */
    public BizException(String message) {
        super(message);
        this.code = 500;
    }

    /**
     * 使用默认错误码 500 构造，保留原始异常链。
     *
     * @param message 提示文案
     * @param cause   原始异常，仅用于日志
     */
    public BizException(String message, Throwable cause) {
        super(message, cause);
        this.code = 500;
    }

    /**
     * 使用指定的业务错误码构造。
     *
     * @param bizCode 业务错误码，不能为 null
     * @param message 提示文案
     */
    public BizException(Integer bizCode, String message) {
        super(message);
        this.code = bizCode;
    }
}
