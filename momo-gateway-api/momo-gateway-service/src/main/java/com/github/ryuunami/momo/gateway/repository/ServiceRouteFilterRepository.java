package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteFilterEntity;
import com.github.ryuunami.momo.gateway.entity.ServiceRouteResponseEntity;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceRouteFilterExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 业务系统接口数据过滤 Repository
 */
public interface ServiceRouteFilterRepository
        extends ReactiveCrudRepository<ServiceRouteFilterEntity, String>,
        ServiceRouteFilterExecutor
{

    Flux<ServiceRouteFilterEntity> findByEnable(String enable);

    Flux<ServiceRouteFilterEntity> findByServiceRouteId(String serviceRouteId);

    Flux<ServiceRouteFilterEntity> findByServiceRouteIdIn(List<String> serviceRouteId);

    Flux<ServiceRouteFilterEntity> findByServiceRouteIdAndEnable(String serviceRouteId, String enable);

    Mono<Void> deleteByServiceRouteId(String serviceRouteId);

    Mono<Boolean> existsByServiceRouteIdAndFilterHeaderAndFilterPosition(
            String serviceRouteId, String filterHeader, String filterPosition);

    Mono<Boolean> existsByServiceRouteIdAndFilterHeaderAndFilterPositionAndServiceRouteFilterIdNot(
            String serviceRouteId, String filterHeader, String filterPosition, String serviceRouteFilterId);

}
