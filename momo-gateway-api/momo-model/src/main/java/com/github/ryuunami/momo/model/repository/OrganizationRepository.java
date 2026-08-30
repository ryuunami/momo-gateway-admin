package com.github.ryuunami.momo.model.repository;

import com.github.ryuunami.momo.model.entity.OrganizationEntity;
import com.github.ryuunami.momo.model.repository.executor.OrganizationExecutor;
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
