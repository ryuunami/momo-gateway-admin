package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteFilterEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

/**
 * 业务系统接口数据过滤 Repository
 */
public interface ServiceRouteFilterRepository extends ReactiveCrudRepository<ServiceRouteFilterEntity, String> {

    Flux<ServiceRouteFilterEntity> findByEnable(String enable);

    Flux<ServiceRouteFilterEntity> findByServiceRouteId(String serviceRouteId);

    Flux<ServiceRouteFilterEntity> findByServiceRouteIdAndEnable(String serviceRouteId, String enable);

}
