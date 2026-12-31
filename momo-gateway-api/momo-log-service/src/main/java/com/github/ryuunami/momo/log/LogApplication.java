package com.github.ryuunami.momo.log;

import com.github.ryuunami.momo.common.exception.ControllerExceptionHandler;
import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

/**
 * 日志模块启动类
 */
@SpringBootApplication
@Import({ControllerExceptionHandler.class})
public class LogApplication {
    static void main(String[] args) {
        SpringApplication app = new SpringApplication(LogApplication.class);
        app.setBannerMode(Banner.Mode.LOG);
        app.run(args);
    }
}
