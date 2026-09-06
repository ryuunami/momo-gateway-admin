package com.github.ryuunami.momo.gateway.config;

import com.github.ryuunami.momo.gateway.service.GatewayCacheService;
import com.github.ryuunami.momo.gateway.service.ResourceRoleService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

/**
 * 网关配置类
 *
 * @author ryuunami
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class GatewayConfig {

    private final GatewayCacheService gatewayCacheService;
    private final ResourceRoleService resourceRoleService;
//    private final RouteService routeService;

    @PostConstruct
    public Mono<Void> init() {
        log.info("关联缓存初始化开始！");
        gatewayCacheService.addConvertCache()
                .then(Mono.defer(() -> gatewayCacheService.addFilterCache()
                        .then(Mono.defer(() -> {
                            log.info("关联缓存初始化完毕！");
                            return Mono.empty();
                        }))))
                .then(Mono.defer(resourceRoleService::addUrlAndRoleToRedis)
                        .then(Mono.defer(() -> {
                            log.info("权限缓存初始化完毕！");
                            return Mono.empty();
                        }))
                )
                .subscribe();
        return Mono.empty();
    }

//    @PostConstruct
//    public void init() {
//        routeService.reloadRoute().subscribe(log::warn);
//    }
//
//    @Bean
//    public ReactiveJwtDecoder jwtDecoder() {
//        return NimbusReactiveJwtDecoder.withPublicKey(JwtUtils.loadPublicKey()).build();
//    }
//
//    @Bean
//    public RouteDefinitionRepository routeDefinitionRepository(
//            ReactiveRedisTemplate<String, RouteDefinition> reactiveRedisTemplate) {
//        return new RedisRouteDefinitionRepository(reactiveRedisTemplate);
//    }


}
