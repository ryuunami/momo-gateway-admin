package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.CodeFilterTypeEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

/**
 * 机构对应类型代码表 Repository
 */
public interface CodeFilterTypeRepository extends ReactiveCrudRepository<CodeFilterTypeEntity, String> {

    Flux<CodeFilterTypeEntity> findByEnable(String enable);

}
