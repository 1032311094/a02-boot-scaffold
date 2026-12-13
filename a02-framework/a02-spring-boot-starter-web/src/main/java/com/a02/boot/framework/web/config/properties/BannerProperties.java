package com.a02.boot.framework.web.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Banner 配置属性
 */
@Data
@ConfigurationProperties(prefix = "a02.web.banner")
public class BannerProperties {
    /**
     * 是否开启banner
     */
    private boolean enabled = true;
}
