package com.github.ryuunami.momo.gateway.config;

import com.github.ryuunami.momo.gateway.service.GatewayCacheService;
import com.github.ryuunami.momo.gateway.service.ResourceRoleService;
import com.github.ryuunami.momo.gateway.service.RouteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * 网关启动初始化器（缓存与路由加载）
 *
 * @author ryuunami
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class GatewayInitRunner implements ApplicationRunner {

    private final GatewayCacheService gatewayCacheService;
    private final ResourceRoleService resourceRoleService;
    private final RouteService routeService;

    @Override
    public void run(ApplicationArguments args) {
        initCache();
        initRoute();
    }

    public void initCache() {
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
                .doOnError(e -> log.error("关联缓存初始化失败！", e))
                .subscribe();
    }

    public void initRoute() {
        routeService.reloadRoute().subscribe(log::warn);
    }
}
