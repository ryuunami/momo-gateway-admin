package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.RoleResourceEntity;
import com.github.ryuunami.momo.gateway.repository.executor.RoleResourceExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 角色资源关联 Repository
 */
public interface RoleResourceRepository
        extends ReactiveCrudRepository<RoleResourceEntity, String>,
        RoleResourceExecutor {

    Flux<RoleResourceEntity> findByRoleId(String roleId);

    Flux<RoleResourceEntity> findByResourceId(String resourceId);

    Mono<Void> deleteByRoleId(String roleId);

    Mono<Void> deleteByResourceId(String resourceId);

}

