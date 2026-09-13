package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteRequestEntity;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceRouteRequestExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 请求体转换 Repository
 */
public interface ServiceRouteRequestRepository
        extends ReactiveCrudRepository<ServiceRouteRequestEntity, String>,
        ServiceRouteRequestExecutor {

    Flux<ServiceRouteRequestEntity> findByEnable(String enable);

    Flux<ServiceRouteRequestEntity> findByServiceRouteId(String serviceRouteId);

    Flux<ServiceRouteRequestEntity> findByServiceRouteIdIn(List<String> serviceRouteId);

    Flux<ServiceRouteRequestEntity> findByServiceRouteIdAndEnable(String serviceRouteId, String enable);

    Mono<Void> deleteByServiceRouteId(String serviceRouteId);
    
    Mono<Boolean> existsByServiceRouteIdAndConvertPath(String serviceRouteId, String convertPath);

    Mono<Boolean> existsByServiceRouteIdAndConvertPathAndServiceRouteRequestIdNot(
            String serviceRouteId, String convertPath, String serviceRouteRequestId);
    
}
