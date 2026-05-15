package org.springframework.samples.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.samples.service.LoginService;

@Configuration
@ComponentScan(basePackages = "org.springframework.samples")
public class AppConfig {

    @Bean
    public LoginService loginService() {
        return new LoginService();
    }
}