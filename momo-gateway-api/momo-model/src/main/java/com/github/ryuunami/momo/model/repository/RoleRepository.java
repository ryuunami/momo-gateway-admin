package com.github.ryuunami.momo.model.repository;

import com.github.ryuunami.momo.model.entity.RoleEntity;
import com.github.ryuunami.momo.model.repository.executor.RoleExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

/**
 * 角色 Repository
 */
public interface RoleRepository
        extends JpaRepository<RoleEntity, String>,
        RoleExecutor {

    List<RoleEntity> findByRoleCodeIn(Collection<String> roleCodes);

    boolean existsByRoleCode(String roleCode);

    boolean existsByRoleCodeAndRoleIdNot(String roleCode, String roleId);

}
