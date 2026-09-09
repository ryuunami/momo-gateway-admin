package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteParamEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

/**
 * 请求参数转换 Repository
 */
public interface ServiceRouteParamRepository extends ReactiveCrudRepository<ServiceRouteParamEntity, String> {

    Flux<ServiceRouteParamEntity> findByEnable(String enable);

    Flux<ServiceRouteParamEntity> findByServiceRouteId(String serviceRouteId);

    Flux<ServiceRouteParamEntity> findByServiceRouteIdAndEnable(String serviceRouteId, String enable);

}
