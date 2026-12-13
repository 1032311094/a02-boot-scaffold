package com.a02.boot.portal;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * 前台门户服务启动类
 *
 * @author a02-boot
 */
@EnableCaching
@MapperScan("com.a02.boot.module.**.mapper")
@SpringBootApplication(scanBasePackages = {"com.a02.boot.portal", "com.a02.boot.module"})
public class PortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(PortalApplication.class, args);
    }
}

