package com.github.ryuunami.momo.model.repository.executor.impl;

import com.github.ryuunami.momo.model.entity.OrganizationEntity;
import com.github.ryuunami.momo.model.entity.QOrganizationEntity;
import com.github.ryuunami.momo.model.mapper.OrganizationMapper;
import com.github.ryuunami.momo.model.repository.executor.OrganizationExecutor;
import com.github.ryuunami.momo.common.utils.PageHelper;
import com.github.ryuunami.momo.model.vo.AsyncTreeVo;
import com.github.ryuunami.momo.model.vo.OrganizationVo;
import com.github.ryuunami.momo.model.vo.TreeListVo;
import com.github.ryuunami.momo.model.vo.search.OrganizationPageSearch;
import com.github.ryuunami.momo.model.vo.search.OrganizationSearch;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 机构 Executor 实现类
 */
@Repository
@RequiredArgsConstructor
public class OrganizationExecutorImpl implements OrganizationExecutor {

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public PagedModel<OrganizationVo> queryOrganPage(OrganizationPageSearch search) {
        QOrganizationEntity organization = QOrganizationEntity.organizationEntity;
        BooleanBuilder where = new BooleanBuilder();

        if (StringUtils.hasText(search.getOrgName())) {
            where.and(organization.orgName.contains(search.getOrgName()));
        }
        if (StringUtils.hasText(search.getOrgCode())) {
            where.and(organization.orgCode.contains(search.getOrgCode()));
        }
        if (StringUtils.hasText(search.getParentId())) {
            where.and(organization.parentId.eq(search.getParentId()));
        }

        Long total = jpaQueryFactory
                .select(organization.count())
                .from(organization)
                .where(where)
                .fetchOne();
        long totalElements = total != null ? total : 0L;

        if (totalElements == 0) {
            return PageHelper.of(List.of(), search.getNumber(), search.getSize(), 0L);
        }

        List<OrganizationEntity> entities = jpaQueryFactory
                .selectFrom(organization)
                .where(where)
                .orderBy(organization.orgCode.asc().nullsLast(),
                        organization.sortOrder.asc().nullsLast(),
                        organization.createTime.desc().nullsLast())
                .offset(search.getOffset())
                .limit(search.getSize())
                .fetch();
//        List<OrganizationVo> voList = jpaQueryFactory.select(Projections.bean(
//                OrganizationVo.class,
//                organization.orgId,
//                organization.orgName,
//                organization.orgCode,
//                organization.orgType,
//                organization.orgKind,
//                organization.parentId,
//                organization.parentUnit,
//                organization.sortOrder
//        )).from(organization).where(where)
//                .orderBy(organization.sortOrder.asc().nullsLast(), organization.createTime.desc().nullsLast())
//                .offset(search.getOffset())
//                .limit(search.getSize())
//                .fetch();
        List<OrganizationVo> voList = OrganizationMapper.INSTANCE.toVOList(entities);
        return PageHelper.of(voList, search.getNumber(), search.getSize(), totalElements);
    }

    @Override
    public List<OrganizationVo> queryOrgans(OrganizationSearch search) {
        QOrganizationEntity organization = QOrganizationEntity.organizationEntity;
        BooleanBuilder where = new BooleanBuilder();

        if (search != null) {
            if (StringUtils.hasText(search.getOrgName())) {
                where.and(organization.orgName.contains(search.getOrgName()));
            }
            if (StringUtils.hasText(search.getOrgCode())) {
                where.and(organization.orgCode.contains(search.getOrgCode()));
            }
            if (StringUtils.hasText(search.getParentId())) {
                where.and(organization.parentId.eq(search.getParentId()));
            }
        }

        List<OrganizationEntity> entities = jpaQueryFactory
                .selectFrom(organization)
                .where(where)
                .orderBy(organization.orgCode.asc(), organization.sortOrder.asc().nullsLast(), organization.createTime.desc().nullsLast())
                .fetch();

        return OrganizationMapper.INSTANCE.toVOList(entities);
    }

    @Override
    public List<TreeListVo> queryOrganTree() {
        QOrganizationEntity organization = QOrganizationEntity.organizationEntity;
        return jpaQueryFactory
                .select(Projections.fields(
                        TreeListVo.class,
                        organization.orgId.as("id"),
                        organization.parentId.as("pid"),
                        organization.orgName.as("label")
                ))
                .from(organization)
                .orderBy(organization.orgCode.asc().nullsLast(), organization.sortOrder.asc().nullsLast(), organization.createTime.desc().nullsLast())
                .fetch();
    }

    @Override
    public List<AsyncTreeVo> queryOrganTreeAsync(String id) {
        QOrganizationEntity organization = QOrganizationEntity.organizationEntity;
        BooleanBuilder where = new BooleanBuilder();

        if (StringUtils.hasText(id)) {
            where.and(organization.parentId.eq(id));
        } else {
            where.and(organization.parentId.eq("0")
                    .or(organization.parentId.isNull())
                    .or(organization.parentId.isEmpty()));
        }

        List<OrganizationEntity> entities = jpaQueryFactory
                .selectFrom(organization)
                .where(where)
                .orderBy(organization.orgCode.asc(), organization.sortOrder.asc().nullsLast(), organization.createTime.desc().nullsLast())
                .fetch();

        if (entities.isEmpty()) {
            return List.of();
        }

        List<String> orgIds = entities.stream()
                .map(OrganizationEntity::getOrgId)
                .toList();

        List<String> parentIdsWithChildren = jpaQueryFactory
                .select(organization.parentId)
                .distinct()
                .from(organization)
                .where(organization.parentId.in(orgIds))
                .fetch();

        Set<String> hasChildrenSet = new HashSet<>(parentIdsWithChildren);

        return entities.stream()
                .map(entity -> {
                    boolean hasChild = hasChildrenSet.contains(entity.getOrgId());
                    return AsyncTreeVo.builder()
                            .id(entity.getOrgId())
                            .label(entity.getOrgName())
                            .isLeaf(!hasChild)
                            .children(hasChild)
                            .build();
                })
                .toList();
    }
}

