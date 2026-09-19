package com.github.ryuunami.momo.auth.repository;

import com.github.ryuunami.momo.auth.entity.OrganizationEntity;
import com.github.ryuunami.momo.auth.repository.executor.OrganizationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

/**
 * 机构 Repository
 */
public interface OrganizationRepository
        extends JpaRepository<OrganizationEntity, String>,
        OrganizationExecutor {

    boolean existsByParentId(String parentId);

    List<OrganizationEntity> findByOrgIdIn(Collection<String> orgIds);


}
