package com.github.ryuunami.momo.model.repository;

import com.github.ryuunami.momo.model.entity.ClientManageEntity;
import com.github.ryuunami.momo.model.repository.executor.ClientManageExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 客户端管理 Repository
 */
public interface ClientManageRepository
        extends JpaRepository<ClientManageEntity, String>,
        ClientManageExecutor {
}
