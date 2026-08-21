package com.github.ryuunami.momo.auth;

import com.github.ryuunami.momo.common.exception.ControllerExceptionHandler;
import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * 认证模块启动类
 */
@SpringBootApplication
@EnableJpaRepositories(basePackages = {"com.github.ryuunami.momo.model.repository"})
@EntityScan(basePackages = {"com.github.ryuunami.momo.model.entity"})
@Import({ControllerExceptionHandler.class})
@EnableJpaAuditing
public class AuthApplication {
    static void main(String[] args){
        SpringApplication app = new SpringApplication(AuthApplication.class);
        app.setBannerMode(Banner.Mode.LOG);
        app.run(args);
    }
}
