package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.ServiceRoutePathEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

/**
 * 请求路径转换 Repository
 */
public interface ServiceRoutePathRepository extends ReactiveCrudRepository<ServiceRoutePathEntity, String> {

    Flux<ServiceRoutePathEntity> findByEnable(String enable);

    Flux<ServiceRoutePathEntity> findByServiceRouteId(String serviceRouteId);

    Flux<ServiceRoutePathEntity> findByServiceRouteIdAndEnable(String serviceRouteId, String enable);


}
