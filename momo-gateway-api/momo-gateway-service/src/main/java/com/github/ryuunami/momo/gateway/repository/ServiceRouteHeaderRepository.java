package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteHeaderEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

/**
 * 请求头增加 Repository
 */
public interface ServiceRouteHeaderRepository extends ReactiveCrudRepository<ServiceRouteHeaderEntity, String> {

    Flux<ServiceRouteHeaderEntity> findByEnable(String enable);

    Flux<ServiceRouteHeaderEntity> findByServiceRouteId(String serviceRouteId);

    Flux<ServiceRouteHeaderEntity> findByServiceRouteIdAndEnable(String serviceRouteId, String enable);
}
