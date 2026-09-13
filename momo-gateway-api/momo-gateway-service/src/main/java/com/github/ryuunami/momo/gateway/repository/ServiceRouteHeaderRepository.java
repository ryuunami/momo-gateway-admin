package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteHeaderEntity;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceRouteHeaderExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 请求头增加 Repository
 */
public interface ServiceRouteHeaderRepository
        extends ReactiveCrudRepository<ServiceRouteHeaderEntity, String>,
        ServiceRouteHeaderExecutor {

    Flux<ServiceRouteHeaderEntity> findByEnable(String enable);

    Flux<ServiceRouteHeaderEntity> findByServiceRouteId(String serviceRouteId);

    Flux<ServiceRouteHeaderEntity> findByServiceRouteIdIn(List<String> serviceRouteId);

    Flux<ServiceRouteHeaderEntity> findByServiceRouteIdAndEnable(String serviceRouteId, String enable);

    Mono<Void> deleteByServiceRouteId(String serviceRouteId);

    Mono<Boolean> existsByServiceRouteIdAndHeaderKey(String serviceRouteId, String headerKey);

    Mono<Boolean> existsByServiceRouteIdAndHeaderKeyAndServiceRouteHeaderIdNot(
            String serviceRouteId, String headerKey, String serviceRouteHeaderId);
}
