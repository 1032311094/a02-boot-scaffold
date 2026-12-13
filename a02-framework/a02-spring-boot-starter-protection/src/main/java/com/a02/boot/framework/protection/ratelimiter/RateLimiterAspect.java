package com.a02.boot.framework.protection.ratelimiter;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.a02.boot.framework.core.exception.BizException;
import com.a02.boot.framework.core.utils.IPUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

import static com.a02.boot.framework.common.enums.ResponseEnum.TO_MANY_REQUESTS;

/**
 * 限流切面
 */
@Slf4j
@Aspect
@RequiredArgsConstructor
public class RateLimiterAspect {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ExpressionParser parser = new SpelExpressionParser();
    private final DefaultParameterNameDiscoverer discoverer = new DefaultParameterNameDiscoverer();

    @Before("@annotation(com.a02.boot.framework.protection.ratelimiter.RateLimiter) || @annotation(com.a02.boot.framework.protection.ratelimiter.RateLimiters)")
    public void doBefore(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        // 获取所有限流注解
        RateLimiter[] rateLimiters = method.getAnnotationsByType(RateLimiter.class);

        // 依次检查每个限流规则
        for (RateLimiter rateLimiter : rateLimiters) {
            checkRateLimit(joinPoint, rateLimiter);
        }
    }

    private void checkRateLimit(JoinPoint joinPoint, RateLimiter rateLimiter) {

        String key = buildKey(joinPoint, rateLimiter);

        // 获取请求信息
        HttpServletRequest request = getRequest();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String method = signature.getDeclaringTypeName() + "." + signature.getName();
        String httpMethod = request != null ? request.getMethod() : "UNKNOWN";
        String uri = request != null ? request.getRequestURI() : "UNKNOWN";
        String ip = request != null ? IPUtils.getIpAddr(request) : "UNKNOWN";
        Long userId = getCurrentUserId();

        long windowMillis = rateLimiter.timeUnit().toMillis(rateLimiter.time());
        long windowStart = (System.currentTimeMillis() / windowMillis) * windowMillis;
        String windowKey = key + ":" + windowStart;

        Long currentCount = redisTemplate.opsForValue().increment(windowKey);
        if (currentCount != null && currentCount == 1) {
            redisTemplate.expire(windowKey, rateLimiter.time(), rateLimiter.timeUnit());
        }

        if (currentCount == null || currentCount > rateLimiter.count()) {
            log.warn("[限流拦截] 请求被限流 | URI: {} {} | 方法: {} | 用户ID: {} | IP: {} | 限流Key: {} | 限流规则: {}次/{}{} | 限流类型: {}",
                    httpMethod, uri, method, userId, ip, key, rateLimiter.count(), rateLimiter.time(),
                    rateLimiter.timeUnit().name().toLowerCase(), rateLimiter.limitType());
            throw new BizException(TO_MANY_REQUESTS.getCode(), TO_MANY_REQUESTS.getMessage());
        }

        if (log.isDebugEnabled()) {
            log.debug("[限流通过] URI: {} {} | 方法: {} | 用户ID: {} | IP: {} | 限流Key: {} | 限流规则: {}次/{}{}",
                    httpMethod, uri, method, userId, ip, key, rateLimiter.count(), rateLimiter.time(),
                    rateLimiter.timeUnit().name().toLowerCase());
        }
    }

    private String buildKey(JoinPoint joinPoint, RateLimiter rateLimiter) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String methodKey = signature.getDeclaringTypeName() + "#" + signature.getName();

        StringBuilder keyBuilder = new StringBuilder(rateLimiter.prefix())
                .append(":")
                .append(methodKey);

        switch (rateLimiter.limitType()) {
            case IP -> keyBuilder.append(":").append(getClientIp());
            case USER -> keyBuilder.append(":").append(getUserId());
            case CUSTOM -> {
                String customKey = parseSpEL(joinPoint, rateLimiter.key());
                if (StrUtil.isNotBlank(customKey)) {
                    keyBuilder.append(":").append(customKey);
                } else {
                    log.warn("[限流警告] CUSTOM 类型限流 Key 解析为空，使用默认 Key | 方法: {} | SpEL: {}", methodKey, rateLimiter.key());
                }
            }
            default -> {
            }
        }

        return keyBuilder.toString();
    }

    /**
     * 解析 SpEL 表达式
     */
    private String parseSpEL(JoinPoint joinPoint, String spel) {
        if (StrUtil.isBlank(spel)) {
            return "";
        }

        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            String[] parameterNames = discoverer.getParameterNames(method);
            Object[] args = joinPoint.getArgs();

            // 创建 SpEL 上下文
            EvaluationContext context = new StandardEvaluationContext();
            if (parameterNames != null) {
                for (int i = 0; i < parameterNames.length; i++) {
                    context.setVariable(parameterNames[i], args[i]);
                }
            }

            // 解析表达式
            Expression expression = parser.parseExpression(spel);
            Object value = expression.getValue(context);
            return value != null ? value.toString() : "";
        } catch (Exception e) {
            log.error("[限流错误] SpEL 表达式解析失败 | SpEL: {} | 错误: {}", spel, e.getMessage(), e);
            return "";
        }
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    private String getClientIp() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return "unknown";
        }
        return IPUtils.getIpAddr(request);
    }

    private String getUserId() {
        if (!StpUtil.isLogin()) {
            return "anonymous";
        }
        return String.valueOf(StpUtil.getLoginId());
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
}
