package com.github.ryuunami.momo.model.repository.executor.impl;

import com.github.ryuunami.momo.model.entity.QRoleEntity;
import com.github.ryuunami.momo.model.entity.QUserRoleEntity;
import com.github.ryuunami.momo.model.entity.RoleEntity;
import com.github.ryuunami.momo.model.repository.executor.RoleExecutor;
import com.github.ryuunami.momo.model.vo.RoleVo;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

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

    @Override
    public List<RoleEntity> queryRolesByUserIdAndClientId(String userId, String clientId) {
        QUserRoleEntity userRole = QUserRoleEntity.userRoleEntity;
        QRoleEntity role = QRoleEntity.roleEntity;

        BooleanBuilder where = new BooleanBuilder();
        where.and(userRole.roleId.eq(role.roleId));
        where.and(userRole.userId.eq(userId));

        // 仅当 clientId 有值时才追加客户端过滤条件，避免 eq(null)
        if (StringUtils.hasText(clientId)) {
            where.and(role.clientId.eq(clientId).or(role.isPublic.eq("1")));
        }

        return jpaQueryFactory.select(role)
                .from(userRole, role)
                .where(where)
                .fetch();
    }
}
