package com.github.ryuunami.momo.model.repository;

import com.github.ryuunami.momo.model.entity.OrganizationEntity;
import com.github.ryuunami.momo.model.repository.executor.OrganizationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 机构 Repository
 */
public interface OrganizationRepository
        extends JpaRepository<OrganizationEntity, String>,
        OrganizationExecutor {

    boolean existsByParentId(String parentId);


}
