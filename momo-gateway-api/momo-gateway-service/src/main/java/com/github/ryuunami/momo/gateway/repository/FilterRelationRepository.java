package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.FilterRelationEntity;
import com.github.ryuunami.momo.gateway.repository.executor.FilterRelationExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

/**
 * 过滤关联关系 Repository
 */
public interface FilterRelationRepository
        extends ReactiveCrudRepository<FilterRelationEntity, String>,
        FilterRelationExecutor {

    Flux<FilterRelationEntity> findByFilterId(String filterId);

    Flux<FilterRelationEntity> findByFilterIdIn(Collection<String> filterIds);

    Mono<Void> deleteByFilterId(String filterId);

    Mono<Void> deleteByFilterIdIn(Collection<String> filterIds);

    Mono<Boolean> existsByFilterIdAndRelationId(String filterId, String relationId);

    Mono<Boolean> existsByFilterIdAndRelationIdAndFilterRelationIdNot(
            String filterId, String relationId, String filterRelationId);

}
