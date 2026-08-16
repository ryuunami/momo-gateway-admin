package com.github.ryuunami.momo.model.repository.executor.impl;

import com.github.ryuunami.momo.model.entity.QRoleEntity;
import com.github.ryuunami.momo.model.entity.QUserRoleEntity;
import com.github.ryuunami.momo.model.entity.RoleEntity;
import com.github.ryuunami.momo.model.repository.executor.RoleExecutor;
import com.github.ryuunami.momo.model.vo.RoleVo;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 角色 Executor 实现类
 */
@Repository
@RequiredArgsConstructor
public class RoleExecutorImpl implements RoleExecutor {

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public List<RoleEntity> queryRolesByUserId(String userId) {
        QUserRoleEntity userRole = QUserRoleEntity.userRoleEntity;
        QRoleEntity role = QRoleEntity.roleEntity;
        return jpaQueryFactory.select(role)
                .from(userRole, role)
                .where(userRole.roleId.eq(role.roleId)
                        .and(userRole.userId.eq(userId))
                ).fetch();
    }
}
