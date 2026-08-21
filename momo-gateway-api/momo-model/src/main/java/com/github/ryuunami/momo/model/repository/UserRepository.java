package com.github.ryuunami.momo.model.repository;

import com.github.ryuunami.momo.model.entity.UserEntity;
import com.github.ryuunami.momo.model.repository.executor.UserExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * 用户 Repository
 */
public interface UserRepository
        extends JpaRepository<UserEntity, String>,
        UserExecutor {

    Optional<UserEntity> findFirstByLoginId(String loginId);

    boolean existsByOrgId(String orgId);

    boolean existsByLoginId(String loginId);

    boolean existsByLoginIdAndUserIdNot(String loginId, String userId);

}
