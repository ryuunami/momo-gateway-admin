package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.ServiceEntity;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceExecutor;
import com.github.ryuunami.momo.gateway.vo.search.ServiceSearch;
import org.springframework.data.domain.Page;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 业务系统服务信息 Repository
 */
public interface ServiceRepository
        extends ReactiveCrudRepository<ServiceEntity, String>,
        ServiceExecutor {

    Flux<ServiceEntity> findByEnable(String enable);

    Flux<ServiceEntity> findByServiceIdIn(List<String> businessIds);

}
