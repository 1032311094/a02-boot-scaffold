package com.a02.boot.framework.web.trace;

import cn.hutool.core.lang.UUID;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * traceId 过滤器。
 *
 * <p>在请求进入时把 traceId 写入 MDC，使本次请求内所有日志（包括异常处理器打出的日志）
 * 都能通过日志 pattern 的 {@code %X{traceId}} 输出同一个值；请求结束后清理，避免线程复用导致串号。
 *
 * <p>traceId 优先复用请求头 {@value #TRACE_ID_HEADER}，缺省时生成一个，并回写到响应头便于客户端排查。
 *
 * @author a02-boot
 */
public class TraceIdFilter extends OncePerRequestFilter {

    /**
     * traceId 请求/响应头
     */
    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    /**
     * traceId 在 MDC 中的 key
     */
    public static final String TRACE_ID_MDC_KEY = "traceId";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String traceId = request.getHeader(TRACE_ID_HEADER);
        if (traceId == null || traceId.isBlank()) {
            traceId = UUID.fastUUID().toString(true);
        }

        MDC.put(TRACE_ID_MDC_KEY, traceId);
        response.setHeader(TRACE_ID_HEADER, traceId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(TRACE_ID_MDC_KEY);
        }
    }
}
