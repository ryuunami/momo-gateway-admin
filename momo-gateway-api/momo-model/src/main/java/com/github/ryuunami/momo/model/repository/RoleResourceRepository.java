package com.github.ryuunami.momo.model.repository;

import com.github.ryuunami.momo.model.entity.RoleResourceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 角色资源关联 Repository
 *
 * @author ryuunami
 */
public interface RoleResourceRepository extends JpaRepository<RoleResourceEntity, String> {

    /**
     * 根据角色ID查询角色资源关联列表
     *
     * @param roleId 角色ID
     * @return 角色资源关联列表
     */
    List<RoleResourceEntity> findByRoleId(String roleId);

    /**
     * 根据角色ID删除角色资源关联记录
     *
     * @param roleId 角色ID
     */
    void deleteByRoleId(String roleId);

    /**
     * 删除角色资源
     * @param resourceId
     * @return
     */
    long deleteByResourceId(String resourceId);


}
