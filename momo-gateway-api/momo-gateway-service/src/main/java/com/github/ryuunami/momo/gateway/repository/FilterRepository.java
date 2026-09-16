package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.FilterEntity;
import com.github.ryuunami.momo.gateway.repository.executor.FilterExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 过滤配置信息 Repository
 */
public interface FilterRepository
        extends ReactiveCrudRepository<FilterEntity, String>,
        FilterExecutor {

    Flux<FilterEntity> findByEnable(String enable);

    Flux<FilterEntity> findByOrgId(String orgId);

    Flux<FilterEntity> findByFilterType(String filterType);

    Mono<FilterEntity> findByOrgIdAndFilterType(String orgId, String filterType);

    Mono<Boolean> existsByOrgIdAndFilterType(String orgId, String filterType);

    Mono<Boolean> existsByOrgIdAndFilterTypeAndFilterIdNot(String orgId, String filterType, String filterId);

    Mono<Void> deleteByOrgIdAndFilterType(String orgId, String filterType);

}
