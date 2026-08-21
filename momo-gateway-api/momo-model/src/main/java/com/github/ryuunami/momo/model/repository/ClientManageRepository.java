package com.github.ryuunami.momo.model.repository;

import com.github.ryuunami.momo.model.entity.ClientManageEntity;
import com.github.ryuunami.momo.model.repository.executor.ClientManageExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * 客户端管理 Repository
 */
public interface ClientManageRepository
        extends JpaRepository<ClientManageEntity, String>,
        ClientManageExecutor {

    boolean existsByClientId(String clientId);

    boolean existsByClientIdAndClientManageIdNot(String clientId, String clientManageId);

    Optional<ClientManageEntity> findByClientId(String clientId);

}
