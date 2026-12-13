package com.a02.boot.framework.protection.config;

import com.a02.boot.framework.protection.idempotent.DefaultIdempotentKeyResolver;
import com.a02.boot.framework.protection.idempotent.IdempotentAspect;
import com.a02.boot.framework.protection.idempotent.IdempotentKeyResolver;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * 幂等性自动配置
 */
@AutoConfiguration(after = RedisTemplate.class)
@ConditionalOnProperty(prefix = "a02.protection.idempotent", name = "enabled", havingValue = "true", matchIfMissing = true)
public class IdempotentAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public IdempotentKeyResolver idempotentKeyResolver(ObjectMapper objectMapper) {
        return new DefaultIdempotentKeyResolver(objectMapper);
    }

    @Bean
    public IdempotentAspect idempotentAspect(RedisTemplate<String, Object> redisTemplate,
                                             IdempotentKeyResolver keyResolver,
                                             ObjectMapper objectMapper) {
        return new IdempotentAspect(redisTemplate, keyResolver, objectMapper);
    }
}
