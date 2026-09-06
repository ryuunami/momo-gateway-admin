package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.ConvertRelationEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * ID关联 Repository
 */
public interface ConvertRelationRepository extends ReactiveCrudRepository<ConvertRelationEntity, String> {

    Flux<ConvertRelationEntity> findByEnable(String enable);

    Flux<ConvertRelationEntity> findByConvertType(String convertType);

    Flux<ConvertRelationEntity> findBySourceId(String sourceId);

    Flux<ConvertRelationEntity> findByTargetId(String targetId);

    Flux<ConvertRelationEntity> findByConvertTypeAndEnable(String convertType, String enable);

    Mono<ConvertRelationEntity> findByConvertTypeAndSourceIdAndEnable(String convertType, String sourceId, String enable);

}
