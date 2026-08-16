package com.github.ryuunami.momo.model.repository.executor.impl;

import com.github.ryuunami.momo.model.entity.QResourceEntity;
import com.github.ryuunami.momo.model.entity.QRoleResourceEntity;
import com.github.ryuunami.momo.model.entity.ResourceEntity;
import com.github.ryuunami.momo.model.repository.executor.ResourceExecutor;
import com.github.ryuunami.momo.model.utils.AuthCode;
import com.github.ryuunami.momo.model.vo.ResourceVo;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 业务系统资源 Executor 实现类
 */
@Repository
@RequiredArgsConstructor
public class ResourceExecutorImpl implements ResourceExecutor {

    private final JPAQueryFactory jpaQueryFactory;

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
}
