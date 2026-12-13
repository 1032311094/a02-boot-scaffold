package com.a02.boot.framework.social.config;

import com.a02.boot.framework.social.SocialLogin;
import com.a02.boot.framework.social.factory.SocialLoginFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

import java.util.Collections;
import java.util.List;

/**
 * 社交登录自动配置。
 */
@AutoConfiguration
@ComponentScan("com.a02.boot.framework.social")
public class SocialLoginAutoConfiguration {

    /**
     * 注册三方登录工厂。
     * <p>
     * 会自动收集容器中所有 {@link SocialLogin} 实现并注册到工厂中。
     */
    @Bean
    @ConditionalOnMissingBean
    public SocialLoginFactory socialLoginFactory(ObjectProvider<List<SocialLogin>> socialLoginsProvider) {
        List<SocialLogin> socialLogins = socialLoginsProvider.getIfAvailable(Collections::emptyList);
        return new SocialLoginFactory(socialLogins);
    }
}
