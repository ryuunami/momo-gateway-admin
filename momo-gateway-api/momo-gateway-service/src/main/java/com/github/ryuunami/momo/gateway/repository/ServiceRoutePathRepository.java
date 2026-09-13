package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.ServiceRoutePathEntity;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceRoutePathExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 请求路径转换 Repository
 */
public interface ServiceRoutePathRepository
        extends ReactiveCrudRepository<ServiceRoutePathEntity, String> ,
        ServiceRoutePathExecutor {

    Flux<ServiceRoutePathEntity> findByEnable(String enable);

    Flux<ServiceRoutePathEntity> findByServiceRouteId(String serviceRouteId);

    Flux<ServiceRoutePathEntity> findByServiceRouteIdIn(List<String> serviceRouteId);

    Flux<ServiceRoutePathEntity> findByServiceRouteIdAndEnable(String serviceRouteId, String enable);

    Mono<Void> deleteByServiceRouteId(String serviceRouteId);


    Mono<Boolean> existsByServiceRouteIdAndPathPosition(String serviceRouteId, int pathPosition);

    Mono<Boolean> existsByServiceRouteIdAndPathPositionAndServiceRoutePathIdNot(
            String serviceRouteId, int pathPosition, String serviceRoutePathId);

}
