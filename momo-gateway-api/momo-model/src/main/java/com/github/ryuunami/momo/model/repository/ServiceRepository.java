package com.github.ryuunami.momo.model.repository;

import com.github.ryuunami.momo.model.entity.ServiceEntity;
import com.github.ryuunami.momo.model.repository.executor.ServiceExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 业务系统服务信息 Repository
 */
public interface ServiceRepository
        extends JpaRepository<ServiceEntity, String>,
        ServiceExecutor {

    boolean existsByServiceName(String serviceName);

    boolean existsByServiceNameAndServiceIdNot(String serviceName, String serviceId);

}
