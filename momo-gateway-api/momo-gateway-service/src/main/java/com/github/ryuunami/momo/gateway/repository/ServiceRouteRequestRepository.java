package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteRequestEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

/**
 * 请求体转换 Repository
 */
public interface ServiceRouteRequestRepository extends ReactiveCrudRepository<ServiceRouteRequestEntity, String> {

    Flux<ServiceRouteRequestEntity> findByEnable(String enable);

    Flux<ServiceRouteRequestEntity> findByServiceRouteId(String serviceRouteId);

    Flux<ServiceRouteRequestEntity> findByServiceRouteIdAndEnable(String serviceRouteId, String enable);

}
