package com.github.ryuunami.momo.model.repository;

import com.github.ryuunami.momo.model.entity.UserRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 用户角色关联 Repository
 *
 * @author ryuunami
 */
public interface UserRoleRepository extends JpaRepository<UserRoleEntity, String> {

    /**
     * 根据用户ID查询用户角色关联列表
     *
     * @param userId 用户ID
     * @return 用户角色关联列表
     */
    List<UserRoleEntity> findByUserId(String userId);

    /**
     * 根据用户ID删除用户角色关联记录
     *
     * @param userId 用户ID
     */
    void deleteByUserId(String userId);

}
