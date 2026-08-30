package com.github.ryuunami.momo.gateway.repository;

import com.github.ryuunami.momo.gateway.entity.ServiceEntity;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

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
