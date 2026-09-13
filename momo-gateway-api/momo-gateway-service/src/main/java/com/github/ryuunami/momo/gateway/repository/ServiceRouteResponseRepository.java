package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteResponseEntity;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceRouteResponseExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 响应信息转换 Repository
 */
public interface ServiceRouteResponseRepository
        extends ReactiveCrudRepository<ServiceRouteResponseEntity, String>,
        ServiceRouteResponseExecutor {

    Flux<ServiceRouteResponseEntity> findByEnable(String enable);

    Flux<ServiceRouteResponseEntity> findByServiceRouteId(String serviceRouteId);

    Flux<ServiceRouteResponseEntity> findByServiceRouteIdIn(List<String> serviceRouteId);

    Flux<ServiceRouteResponseEntity> findByServiceRouteIdAndEnable(String serviceRouteId, String enable);

    Mono<Void> deleteByServiceRouteId(String serviceRouteId);

    Mono<Boolean> existsByServiceRouteIdAndConvertPath(String serviceRouteId, String convertPath);

    Mono<Boolean> existsByServiceRouteIdAndConvertPathAndServiceRouteResponseIdNot(
            String serviceRouteId, String convertPath, String serviceRouteResponseId);
}
