package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.CodeProcessMethodEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

/**
 * 代码表-无关联处理方式 Repository
 */
public interface CodeProcessMethodRepository extends ReactiveCrudRepository<CodeProcessMethodEntity, String> {

    Flux<CodeProcessMethodEntity> findByEnable(String enable);

}
