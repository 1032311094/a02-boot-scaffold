package com.a02.boot.framework.protection.idempotent;

import cn.dev33.satoken.stp.StpUtil;
import com.a02.boot.framework.core.exception.BizException;
import com.a02.boot.framework.core.utils.IPUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

/**
 * 幂等性切面
 */
@Slf4j
@Aspect
@RequiredArgsConstructor
public class IdempotentAspect {

    private final RedisTemplate<String, Object> redisTemplate;
    private final IdempotentKeyResolver keyResolver;
    private final ObjectMapper objectMapper;

    @Around("@annotation(com.a02.boot.framework.protection.idempotent.Idempotent)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method methodObj = signature.getMethod();
        Idempotent idempotent = methodObj.getAnnotation(Idempotent.class);
        if (idempotent == null) {
            return joinPoint.proceed();
        }

        // 生成幂等 Key
        String key = keyResolver.resolve(joinPoint, idempotent);

        // 获取请求信息
        HttpServletRequest request = getRequest();
        String method = signature.getDeclaringTypeName() + "." + signature.getName();
        String httpMethod = request != null ? request.getMethod() : "UNKNOWN";
        String uri = request != null ? request.getRequestURI() : "UNKNOWN";
        String ip = request != null ? IPUtils.getIpAddr(request) : "UNKNOWN";
        Long userId = getCurrentUserId();
        String params = formatParams(signature.getParameterNames(), joinPoint.getArgs());

        // 尝试设置 Key（只有不存在时才能设置成功）
        Boolean setResult = redisTemplate.opsForValue().setIfAbsent(key, "1", idempotent.timeout(), idempotent.timeUnit());
        boolean success = Boolean.TRUE.equals(setResult);

        if (!success) {
            log.warn("[幂等拦截] 重复请求被拦截 | URI: {} {} | 方法: {} | 用户ID: {} | IP: {} | 幂等Key: {} | 过期时间: {}{} | 请求参数: {}",
                    httpMethod, uri, method, userId, ip, key, idempotent.timeout(), idempotent.timeUnit().name().toLowerCase(), params);
            throw new BizException("重复请求");
        }

        if (log.isDebugEnabled()) {
            log.debug("[幂等通过] URI: {} {} | 方法: {} | 用户ID: {} | IP: {} | 幂等Key: {} | 请求参数: {}",
                    httpMethod, uri, method, userId, ip, key, params);
        }

        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            // 发生异常时删除 Key，允许重试
            redisTemplate.delete(key);
            log.debug("[幂等释放] 业务异常，释放幂等锁 | Key: {} | 异常: {}", key, e.getMessage());
            throw e;
        }
    }

    private Long getCurrentUserId() {
        if (!StpUtil.isLogin()) {
            return null;
        }
        Object loginId = StpUtil.getLoginId();
        if (loginId instanceof Number number) {
            return number.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(loginId));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    private String formatParams(String[] paramNames, Object[] args) {
        if (paramNames == null || args == null || paramNames.length == 0) {
            return "{}";
        }
        try {
            StringBuilder sb = new StringBuilder("{");
            for (int i = 0; i < paramNames.length; i++) {
                if (i > 0) sb.append(", ");
                sb.append("\"").append(paramNames[i]).append("\": ");
                sb.append(objectMapper.writeValueAsString(args[i]));
            }
            sb.append("}");
            return sb.toString();
        } catch (JsonProcessingException e) {
            return "{\"error\": \"参数序列化失败\"}";
        }
    }
}
