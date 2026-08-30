package com.github.ryuunami.momo.gateway.config;

import cn.com.eui.exchange.gateway.service.ExchangeCacheService;
import cn.com.eui.exchange.gateway.service.ResourceAuthorityService;
import cn.com.eui.exchange.gateway.support.JwtUtils;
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
 * <TODO description class purpose>
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/10/25 16:58
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class GatewayConfig {

    private final ExchangeCacheService exchangeCacheService;
    private final ResourceAuthorityService resourceAuthorityService;
    private final RouteService routeService;

    @PostConstruct
    public Mono<Void> init() {
        log.info("关联缓存初始化开始！");
        exchangeCacheService.addPsCache()
                .then(Mono.defer(() -> exchangeCacheService.addRegionCache()
                        .then(Mono.defer(() -> {
                            log.info("关联缓存初始化完毕！");
                            return Mono.empty();
                        }))))
                .then(Mono.defer(resourceAuthorityService::addUrlAndAuthToRedis)
                        .then(Mono.defer(() -> {
                            log.info("权限缓存初始化完毕！");
                            return Mono.empty();
                        }))
                )
                .subscribe();
        return Mono.empty();
    }

    @PostConstruct
    public void init() {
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
