package com.github.ryuunami.momo.task;

import com.github.ryuunami.momo.common.exception.ControllerExceptionHandler;
import org.springframework.boot.Banner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 任务调度服务启动类
 *
 */
@SpringBootApplication
@Import({ControllerExceptionHandler.class})
@EnableJpaAuditing
@EnableScheduling
public class TaskApplication {
    public static void main(String [] args){
        new SpringApplicationBuilder()
                .sources(TaskApplication.class)
                .bannerMode(Banner.Mode.LOG)
                .run(args);
    }
}
