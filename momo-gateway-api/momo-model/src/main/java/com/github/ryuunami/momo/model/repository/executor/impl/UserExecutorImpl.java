package com.github.ryuunami.momo.model.repository.executor.impl;

import com.github.ryuunami.momo.model.entity.OrganizationEntity;
import com.github.ryuunami.momo.model.entity.QOrganizationEntity;
import com.github.ryuunami.momo.model.entity.QUserEntity;
import com.github.ryuunami.momo.model.entity.UserEntity;
import com.github.ryuunami.momo.model.mapper.UserMapper;
import com.github.ryuunami.momo.model.repository.executor.UserExecutor;
import com.github.ryuunami.momo.common.utils.PageHelper;
import com.github.ryuunami.momo.model.vo.UserVo;
import com.github.ryuunami.momo.model.vo.search.UserPageSearch;
import com.github.ryuunami.momo.model.vo.search.UserSearch;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 用户 Executor 实现类
 */
@Repository
@RequiredArgsConstructor
public class UserExecutorImpl implements UserExecutor {

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public PagedModel<UserVo> queryUserPage(UserPageSearch search) {
        QUserEntity user = QUserEntity.userEntity;
        QOrganizationEntity org = QOrganizationEntity.organizationEntity;
        BooleanBuilder where = new BooleanBuilder();
        if (StringUtils.hasText(search.getUserName())) {
            where.and(user.userName.contains(search.getUserName()));
        }
        if (StringUtils.hasText(search.getLoginId())) {
            where.and(user.loginId.contains(search.getLoginId()));
        }
        if (StringUtils.hasText(search.getOrgId())) {
            OrganizationEntity queryOrg = jpaQueryFactory
                    .selectFrom(org).where(org.orgId.eq(search.getOrgId())).fetchOne();
            if(queryOrg != null){
                where.and(org.treePath.startsWith(queryOrg.getTreePath()));
            }else{
                where.and(user.orgId.eq(search.getOrgId()));
            }
        }
        if (StringUtils.hasText(search.getMobile())) {
            where.and(user.mobile.contains(search.getMobile()));
        }

        Long total = jpaQueryFactory
                .select(user.count())
                .from(user).innerJoin(org)
                .on(user.orgId.eq(org.orgId))
                .where(where)
                .fetchOne();
        long totalElements = total != null ? total : 0L;

        if (totalElements == 0) {
            return PageHelper.of(List.of(), search.getNumber(), search.getSize(), 0L);
        }
        List<UserVo> userVos = jpaQueryFactory.select(Projections.bean(UserVo.class,
                    user.userId,
                user.userName,
                user.loginId,
                user.orgId,
                org.orgName,
                org.parentUnit,
                user.orderNum,
                user.mobile,
                user.enable,
                user.createTime,
                user.updateTime
                )).from(user).innerJoin(org)
                .on(user.orgId.eq(org.orgId))
                .where(where)
                .orderBy(org.orgCode.asc().nullsLast(),
                        org.sortOrder.asc(),
                        user.orderNum.asc().nullsLast(),
                        user.createTime.desc().nullsLast())
                .offset(search.getOffset())
                .limit(search.getSize())
                .fetch();

        return PageHelper.of(userVos, search.getNumber(), search.getSize(), totalElements);
    }

    @Override
    public List<UserVo> queryUsers(UserSearch search) {
        QUserEntity user = QUserEntity.userEntity;
        BooleanBuilder where = new BooleanBuilder();

        if (search != null) {
            if (StringUtils.hasText(search.getUserName())) {
                where.and(user.userName.contains(search.getUserName()));
            }
            if (StringUtils.hasText(search.getLoginId())) {
                where.and(user.loginId.contains(search.getLoginId()));
            }
            if (StringUtils.hasText(search.getOrgId())) {
                where.and(user.orgId.eq(search.getOrgId()));
            }
            if (StringUtils.hasText(search.getMobile())) {
                where.and(user.mobile.contains(search.getMobile()));
            }
        }

        List<UserEntity> entities = jpaQueryFactory
                .selectFrom(user)
                .where(where)
                .orderBy(user.orderNum.asc().nullsLast(), user.createTime.desc().nullsLast())
                .fetch();

        return UserMapper.INSTANCE.toVOList(entities);
    }
}
