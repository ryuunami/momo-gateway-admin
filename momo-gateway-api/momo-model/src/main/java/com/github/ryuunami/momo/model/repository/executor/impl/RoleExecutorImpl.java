package com.github.ryuunami.momo.model.repository.executor.impl;

import com.github.ryuunami.momo.model.entity.QRoleEntity;
import com.github.ryuunami.momo.model.entity.QUserRoleEntity;
import com.github.ryuunami.momo.model.entity.RoleEntity;
import com.github.ryuunami.momo.model.mapper.RoleMapper;
import com.github.ryuunami.momo.model.repository.executor.RoleExecutor;
import com.github.ryuunami.momo.model.utils.PageHelper;
import com.github.ryuunami.momo.model.vo.RoleTidyVo;
import com.github.ryuunami.momo.model.vo.RoleVo;
import com.github.ryuunami.momo.model.vo.search.RolePageSearch;
import com.github.ryuunami.momo.model.vo.search.RoleSearch;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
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
    public PagedModel<RoleVo> queryRolePage(RolePageSearch search) {
        QRoleEntity role = QRoleEntity.roleEntity;
        BooleanBuilder where = new BooleanBuilder();

        if (StringUtils.hasText(search.getRoleName())) {
            where.and(role.roleName.contains(search.getRoleName()));
        }
        if (StringUtils.hasText(search.getRoleCode())) {
            where.and(role.roleCode.contains(search.getRoleCode()));
        }

        Long total = jpaQueryFactory
                .select(role.count())
                .from(role)
                .where(where)
                .fetchOne();
        long totalElements = total != null ? total : 0L;

        if (totalElements == 0) {
            return PageHelper.of(List.of(), search.getNumber(), search.getSize(), 0L);
        }

        List<RoleEntity> entities = jpaQueryFactory
                .selectFrom(role)
                .where(where)
                .orderBy(role.createTime.desc().nullsLast())
                .offset(search.getOffset())
                .limit(search.getSize())
                .fetch();

        List<RoleVo> voList = RoleMapper.INSTANCE.toVOList(entities);
        return PageHelper.of(voList, search.getNumber(), search.getSize(), totalElements);
    }

    @Override
    public List<RoleVo> queryRoles(RoleSearch search) {
        QRoleEntity role = QRoleEntity.roleEntity;
        BooleanBuilder where = new BooleanBuilder();

        if (search != null) {
            if (StringUtils.hasText(search.getRoleName())) {
                where.and(role.roleName.contains(search.getRoleName()));
            }
            if (StringUtils.hasText(search.getRoleCode())) {
                where.and(role.roleCode.contains(search.getRoleCode()));
            }
        }

        List<RoleEntity> entities = jpaQueryFactory
                .selectFrom(role)
                .where(where)
                .orderBy(role.createTime.desc().nullsLast())
                .fetch();

        return RoleMapper.INSTANCE.toVOList(entities);
    }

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

    @Override
    public List<RoleTidyVo> queryAllRoleTidy() {
        QRoleEntity role = QRoleEntity.roleEntity;
        return jpaQueryFactory
                .select(com.querydsl.core.types.Projections.constructor(
                        RoleTidyVo.class,
                        role.roleId,
                        role.roleCode,
                        role.roleName
                ))
                .from(role)
                .orderBy(role.roleCode.asc().nullsLast())
                .fetch();
    }

    @Override
    public List<RoleTidyVo> queryRoleTidysByUserId(String userId) {
        QUserRoleEntity userRole = QUserRoleEntity.userRoleEntity;
        QRoleEntity role = QRoleEntity.roleEntity;
        return jpaQueryFactory
                .select(com.querydsl.core.types.Projections.constructor(
                        RoleTidyVo.class,
                        role.roleId,
                        role.roleCode,
                        role.roleName
                ))
                .from(userRole, role)
                .where(userRole.roleId.eq(role.roleId)
                        .and(userRole.userId.eq(userId)))
                .orderBy(role.roleCode.asc().nullsLast())
                .fetch();
    }
}
