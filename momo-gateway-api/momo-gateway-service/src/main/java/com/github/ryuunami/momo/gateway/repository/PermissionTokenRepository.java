package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.PermissionTokenEntity;
import com.github.ryuunami.momo.gateway.repository.executor.PermissionTokenExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 业务系统令牌信息 Repository
 */
public interface PermissionTokenRepository
        extends ReactiveCrudRepository<PermissionTokenEntity, String>, PermissionTokenExecutor {

    Flux<PermissionTokenEntity> findByEnable(String enable);

    Flux<PermissionTokenEntity> findByServiceId(String serviceId);

    Mono<PermissionTokenEntity> findFirstByServiceId(String serviceId);

    Flux<PermissionTokenEntity> findByServiceIdIn(List<String> serviceIds);

}
