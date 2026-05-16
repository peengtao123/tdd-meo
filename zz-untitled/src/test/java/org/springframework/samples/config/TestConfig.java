package org.springframework.samples.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.samples.service.LoginService;

/**
 * 测试专用配置类（不包含 Web MVC 配置）
 */
@Configuration
@ComponentScan(basePackages = "org.springframework.samples.service")
public class TestConfig {

    @Bean
    public LoginService loginService() {
        return new LoginService();
    }
}
