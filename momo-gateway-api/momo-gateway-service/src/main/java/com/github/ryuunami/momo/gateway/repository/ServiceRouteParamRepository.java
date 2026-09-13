package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteParamEntity;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceRouteParamExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 请求参数转换 Repository
 */
public interface ServiceRouteParamRepository
        extends ReactiveCrudRepository<ServiceRouteParamEntity, String> ,
        ServiceRouteParamExecutor {

    Flux<ServiceRouteParamEntity> findByEnable(String enable);

    Flux<ServiceRouteParamEntity> findByServiceRouteId(String serviceRouteId);

    Flux<ServiceRouteParamEntity> findByServiceRouteIdIn(List<String> serviceRouteId);

    Flux<ServiceRouteParamEntity> findByServiceRouteIdAndEnable(String serviceRouteId, String enable);

    Mono<Void> deleteByServiceRouteId(String serviceRouteId);

    Mono<Boolean> existsByServiceRouteIdAndParamName(String serviceRouteId, String paramName);

    Mono<Boolean> existsByServiceRouteIdAndParamNameAndServiceRouteParamIdNot(
            String serviceRouteId, String paramName, String businessInterfaceParamId);
}
