package com.github.ryuunami.momo.gateway.repository;


import com.github.ryuunami.momo.gateway.entity.ServiceRouteEntity;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceRouteExecutor;
import com.github.ryuunami.momo.model.entity.RoleResourceEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import java.util.List;

/**
 * 角色资源关联 Repository
 *
 * @author ryuunami
 */
public interface ServiceRouteRepository
        extends ReactiveCrudRepository<ServiceRouteEntity, String>
        , ServiceRouteExecutor {



}
