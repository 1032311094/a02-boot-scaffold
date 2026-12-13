package com.a02.boot.framework.protection.config;

import com.a02.boot.framework.protection.ratelimiter.RateLimiterAspect;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * 限流自动配置
 */
@Slf4j
@AutoConfiguration(after = RedisTemplate.class)
@ConditionalOnProperty(prefix = "a02.protection.rate-limiter", name = "enabled", havingValue = "true", matchIfMissing = true)
public class RateLimiterAutoConfiguration {

    @Bean
    public RateLimiterAspect rateLimiterAspect(RedisTemplate<String, Object> redisTemplate) {
        log.info("启用限流功能，初始化 RateLimiterAspect");
        return new RateLimiterAspect(redisTemplate);
    }
}
