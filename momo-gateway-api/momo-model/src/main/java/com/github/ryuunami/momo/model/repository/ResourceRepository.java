package com.github.ryuunami.momo.model.repository;

import com.github.ryuunami.momo.model.entity.ResourceEntity;
import com.github.ryuunami.momo.model.repository.executor.ResourceExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 业务系统资源 Repository
 */
public interface ResourceRepository
        extends JpaRepository<ResourceEntity, String>,
        ResourceExecutor {
}
