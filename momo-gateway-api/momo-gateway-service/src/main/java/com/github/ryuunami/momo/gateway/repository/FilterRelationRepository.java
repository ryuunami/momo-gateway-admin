package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.FilterRelationEntity;
import com.github.ryuunami.momo.gateway.repository.executor.FilterRelationExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

/**
 * 过滤用机构对应业务信息 Repository
 */
public interface FilterRelationRepository
        extends ReactiveCrudRepository<FilterRelationEntity, String>,
        FilterRelationExecutor {

    Flux<FilterRelationEntity> findByEnable(String enable);

    Flux<FilterRelationEntity> findByOrgId(String orgId);

    Flux<FilterRelationEntity> findByFilterType(String filterType);

}
