package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.FilterRelationEntity;
import com.github.ryuunami.momo.gateway.repository.executor.FilterRelationExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 过滤用机构对应业务信息 Repository
 */
public interface FilterRelationRepository
        extends ReactiveCrudRepository<FilterRelationEntity, String>,
        FilterRelationExecutor {

    Flux<FilterRelationEntity> findByEnable(String enable);

    Flux<FilterRelationEntity> findByOrgId(String orgId);

    Flux<FilterRelationEntity> findByFilterType(String filterType);

    Mono<Boolean> existsByOrgIdAndFilterTypeAndRelationId(String organId,
                                                          String relationType,
                                                          String relationId);

    Mono<Boolean> existsByOrgIdAndFilterTypeAndRelationIdAndFilterRelationIdNot(
            String organId, String relationType, String relationId, String organRelationId);

    Mono<Void> deleteByOrgIdAndFilterType(String organId, String filterType);


}
