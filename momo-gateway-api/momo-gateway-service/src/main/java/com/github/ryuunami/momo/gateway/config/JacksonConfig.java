package com.github.ryuunami.momo.gateway.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Jackson ObjectMapper 配置
 * Spring Boot 4 需要显式配置 ObjectMapper
 */
@Configuration
public class JacksonConfig {

    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        // 注册所有模块，包括 JavaTimeModule 等
        objectMapper.findAndRegisterModules();
        return objectMapper;
    }
}

