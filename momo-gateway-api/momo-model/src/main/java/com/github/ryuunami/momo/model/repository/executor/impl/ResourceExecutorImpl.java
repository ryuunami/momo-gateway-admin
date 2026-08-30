package com.github.ryuunami.momo.model.repository.executor.impl;

import com.github.ryuunami.momo.model.entity.QResourceEntity;
import com.github.ryuunami.momo.model.entity.QRoleResourceEntity;
import com.github.ryuunami.momo.model.entity.ResourceEntity;
import com.github.ryuunami.momo.model.mapper.ResourceMapper;
import com.github.ryuunami.momo.model.repository.executor.ResourceExecutor;
import com.github.ryuunami.momo.common.utils.PageHelper;
import com.github.ryuunami.momo.model.vo.ResourceVo;
import com.github.ryuunami.momo.model.vo.search.ResourcePageSearch;
import com.github.ryuunami.momo.model.vo.search.ResourceSearch;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 业务系统资源 Executor 实现类
 */
@Repository
@RequiredArgsConstructor
public class ResourceExecutorImpl implements ResourceExecutor {

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public PagedModel<ResourceVo> queryResourcePage(ResourcePageSearch search) {
        QResourceEntity resource = QResourceEntity.resourceEntity;
        BooleanBuilder where = new BooleanBuilder();

        if (StringUtils.hasText(search.getResourceName())) {
            where.and(resource.resourceName.contains(search.getResourceName()));
        }
        if (search.getParentId() != null) {
            where.and(resource.parentId.eq(search.getParentId().toString()));
        }
        if (search.getClientId() != null) {
            where.and(resource.clientId.eq(search.getClientId().toString()));
        }

        Long total = jpaQueryFactory
                .select(resource.count())
                .from(resource)
                .where(where)
                .fetchOne();
        long totalElements = total != null ? total : 0L;

        if (totalElements == 0) {
            return PageHelper.of(List.of(), search.getNumber(), search.getSize(), 0L);
        }

        List<ResourceEntity> entities = jpaQueryFactory
                .selectFrom(resource)
                .where(where)
                .orderBy(resource.orderNum.asc().nullsLast(), resource.createTime.desc().nullsLast())
                .offset(search.getOffset())
                .limit(search.getSize())
                .fetch();

        List<ResourceVo> voList = ResourceMapper.INSTANCE.toVOList(entities);
        return PageHelper.of(voList, search.getNumber(), search.getSize(), totalElements);
    }

    @Override
    public List<ResourceVo> queryResources(ResourceSearch search) {
        QResourceEntity resource = QResourceEntity.resourceEntity;
        BooleanBuilder where = new BooleanBuilder();

        if (search != null) {
            if (StringUtils.hasText(search.getResourceName())) {
                where.and(resource.resourceName.contains(search.getResourceName()));
            }
            if (search.getParentId() != null) {
                where.and(resource.parentId.eq(search.getParentId().toString()));
            }
            if (search.getClientId() != null) {
                where.and(resource.clientId.eq(search.getClientId().toString()));
            }
        }

        List<ResourceEntity> entities = jpaQueryFactory
                .selectFrom(resource)
                .where(where)
                .orderBy(resource.orderNum.asc().nullsLast(), resource.createTime.desc().nullsLast())
                .fetch();

        return ResourceMapper.INSTANCE.toVOList(entities);
    }

    @Override
    public List<ResourceEntity> getResourcesByRoleIds(List<String> roleIds, String clientId) {
        QResourceEntity resource = QResourceEntity.resourceEntity;
        QRoleResourceEntity roleResource = QRoleResourceEntity.roleResourceEntity;
        return jpaQueryFactory.select(resource)
                .from(resource, roleResource)
                .where(resource.clientId.eq(clientId)
                        .and(resource.enable.eq("1"))
                        .and(resource.resourceId.eq(roleResource.resourceId))
                        .and(roleResource.roleId.in(roleIds))
                ).fetch();
    }

    @Override
    public List<com.github.ryuunami.momo.model.vo.TreeListVo> queryResourceTree(String clientId) {
        QResourceEntity resource = QResourceEntity.resourceEntity;
        BooleanBuilder where = new BooleanBuilder();

        if (StringUtils.hasText(clientId)) {
            where.and(resource.clientId.eq(clientId));
        }

        return jpaQueryFactory
                .select(com.querydsl.core.types.Projections.fields(
                        com.github.ryuunami.momo.model.vo.TreeListVo.class,
                        resource.resourceId.as("id"),
                        resource.parentId.as("pid"),
                        resource.resourceName.as("label")
                ))
                .from(resource)
                .where(where)
                .orderBy(resource.orderNum.asc().nullsLast(), resource.createTime.desc().nullsLast())
                .fetch();
    }
}
