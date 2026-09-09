package com.github.ryuunami.momo.gateway.config;

import com.github.ryuunami.momo.gateway.service.GatewayCacheService;
import com.github.ryuunami.momo.gateway.service.ResourceRoleService;
import com.github.ryuunami.momo.gateway.service.RouteService;
import com.github.ryuunami.momo.gateway.utils.JwtUtils;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.route.RedisRouteDefinitionRepository;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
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
    private final RouteService routeService;

    @PostConstruct
    public Mono<Void> initCache() {
        log.info("关联缓存初始化开始！");
        return gatewayCacheService.addConvertCache()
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
                ).then();
    }

    @PostConstruct
    public void initRoute() {
        routeService.reloadRoute().subscribe(log::warn);
    }

    @Bean
    public ReactiveJwtDecoder jwtDecoder() {
        return NimbusReactiveJwtDecoder.withPublicKey(JwtUtils.loadPublicKey()).build();
    }

    @Bean
    public RouteDefinitionRepository routeDefinitionRepository(
            ReactiveRedisTemplate<String, RouteDefinition> reactiveRedisTemplate) {
        return new RedisRouteDefinitionRepository(reactiveRedisTemplate);
    }


}
