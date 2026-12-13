package com.a02.boot.framework.protection.idempotent;

import cn.dev33.satoken.stp.StpUtil;
import com.a02.boot.framework.core.exception.BizException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

/**
 * 默认幂等 Key 解析器
 */
@RequiredArgsConstructor
public class DefaultIdempotentKeyResolver implements IdempotentKeyResolver {

    private final ObjectMapper objectMapper;

    private static final ExpressionParser PARSER = new SpelExpressionParser();
    private static final ParameterNameDiscoverer NAME_DISCOVERER = new DefaultParameterNameDiscoverer();

    @Override
    public String resolve(JoinPoint joinPoint, Idempotent idempotent) {
        return switch (idempotent.keyStrategy()) {
            case PARAM -> resolveByParam(joinPoint, idempotent);
            case USER_PARAM -> resolveByUserParam(joinPoint, idempotent);
            case USER_URL -> resolveByUserUrl(idempotent);
            case TOKEN -> resolveByToken(idempotent);
            case EXPRESSION -> resolveByExpression(joinPoint, idempotent);
        };
    }

    private String resolveByParam(JoinPoint joinPoint, Idempotent idempotent) {
        String methodKey = getMethodKey(joinPoint);
        String paramHash = getParamHash(joinPoint.getArgs());
        return buildKey(idempotent.prefix(), methodKey, paramHash);
    }

    private String resolveByUserParam(JoinPoint joinPoint, Idempotent idempotent) {
        String userId = getUserId();
        String methodKey = getMethodKey(joinPoint);
        String paramHash = getParamHash(joinPoint.getArgs());
        return buildKey(idempotent.prefix(), userId, methodKey, paramHash);
    }

    private String resolveByUserUrl(Idempotent idempotent) {
        String userId = getUserId();
        String requestUri = getRequestUri();
        return buildKey(idempotent.prefix(), userId, requestUri);
    }

    private String resolveByToken(Idempotent idempotent) {
        HttpServletRequest request = getRequest();
        String token = request.getHeader("X-Idempotent-Token");
        if (!StringUtils.hasText(token)) {
            token = request.getParameter("idempotentToken");
        }
        if (!StringUtils.hasText(token)) {
            throw new BizException("缺少幂等 Token");
        }
        return buildKey(idempotent.prefix(), token);
    }

    private String resolveByExpression(JoinPoint joinPoint, Idempotent idempotent) {
        if (!StringUtils.hasText(idempotent.expression())) {
            throw new BizException("SpEL 表达式不能为空");
        }

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        MethodBasedEvaluationContext context = new MethodBasedEvaluationContext(
                joinPoint.getTarget(), method, joinPoint.getArgs(), NAME_DISCOVERER);
        context.setVariable("methodName", method.getName());
        context.setVariable("args", joinPoint.getArgs());

        String key = PARSER.parseExpression(idempotent.expression()).getValue(context, String.class);
        return buildKey(idempotent.prefix(), key);
    }

    private String getMethodKey(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        return signature.getDeclaringTypeName() + "#" + signature.getName();
    }

    private String getParamHash(Object[] args) {
        if (args == null || args.length == 0) {
            return "empty";
        }
        try {
            String json = objectMapper.writeValueAsString(args);
            return DigestUtils.md5DigestAsHex(json.getBytes(StandardCharsets.UTF_8));
        } catch (JsonProcessingException e) {
            return String.valueOf(args.hashCode());
        }
    }

    private String getUserId() {
        if (!StpUtil.isLogin()) {
            return "anonymous";
        }
        return String.valueOf(StpUtil.getLoginId());
    }

    private String getRequestUri() {
        return getRequest().getRequestURI();
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new BizException("无法获取当前请求");
        }
        return attributes.getRequest();
    }

    private String buildKey(String... parts) {
        return String.join(":", parts);
    }
}
