package com.github.ryuunami.momo.gateway;

import com.github.ryuunami.momo.common.exception.ControllerExceptionWebfluxHandler;
import org.springframework.boot.Banner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Import;
import org.springframework.data.r2dbc.config.EnableR2dbcAuditing;

@SpringBootApplication
@EnableR2dbcAuditing
@Import({ControllerExceptionWebfluxHandler.class})
public class GatewayApplication {

    static void main(String[] args) {
        System.setProperty("reactor.netty.pool.leasingStrategy", "lifo");
        new SpringApplicationBuilder()
                .sources(GatewayApplication.class)
                .bannerMode(Banner.Mode.LOG)
                .run(args);
    }
}
