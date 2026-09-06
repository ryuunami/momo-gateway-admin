package com.github.ryuunami.momo.gateway.repository;


import com.github.ryuunami.momo.gateway.entity.ServiceRouteEntity;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceRouteExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 业务系统服务路由 Repository
 *
 * @author ryuunami
 */
public interface ServiceRouteRepository
        extends ReactiveCrudRepository<ServiceRouteEntity, String>
        , ServiceRouteExecutor {

    Flux<ServiceRouteEntity> findByEnable(String enable);

    Flux<ServiceRouteEntity> findByServiceId(String serviceId);

    Mono<Boolean> existsByServiceId(String serviceId);

}
