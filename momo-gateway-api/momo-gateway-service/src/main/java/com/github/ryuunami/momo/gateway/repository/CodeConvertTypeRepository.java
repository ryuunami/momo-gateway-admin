package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.CodeConvertTypeEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

/**
 * 转换类型码表 Repository
 */
public interface CodeConvertTypeRepository extends ReactiveCrudRepository<CodeConvertTypeEntity, String> {

    Flux<CodeConvertTypeEntity> findByEnable(String enable);

}
