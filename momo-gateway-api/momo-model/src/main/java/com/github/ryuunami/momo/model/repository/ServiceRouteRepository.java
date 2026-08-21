package com.github.ryuunami.momo.model.repository;

import com.github.ryuunami.momo.model.entity.ServiceRouteEntity;
import com.github.ryuunami.momo.model.repository.executor.ServiceRouteExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 业务系统服务路由 Repository
 */
public interface ServiceRouteRepository
        extends JpaRepository<ServiceRouteEntity, String>,
        ServiceRouteExecutor {

    boolean existsByServiceId(String serviceId);

    boolean existsByServiceIdAndRouteName(String serviceId, String routeName);

    boolean existsByServiceIdAndRouteNameAndServiceRouteIdNot(String serviceId, String routeName, String serviceRouteId);

}
