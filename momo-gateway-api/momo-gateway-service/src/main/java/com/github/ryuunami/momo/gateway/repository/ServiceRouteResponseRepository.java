package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteResponseEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

/**
 * 响应信息转换 Repository
 */
public interface ServiceRouteResponseRepository extends ReactiveCrudRepository<ServiceRouteResponseEntity, String> {

    Flux<ServiceRouteResponseEntity> findByEnable(String enable);

    Flux<ServiceRouteResponseEntity> findByServiceRouteId(String serviceRouteId);

    Flux<ServiceRouteResponseEntity> findByServiceRouteIdAndEnable(String serviceRouteId, String enable);

}
