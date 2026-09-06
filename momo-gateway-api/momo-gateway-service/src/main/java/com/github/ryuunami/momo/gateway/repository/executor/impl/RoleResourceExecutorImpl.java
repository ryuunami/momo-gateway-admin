package com.github.ryuunami.momo.gateway.repository.executor.impl;

import com.github.ryuunami.momo.gateway.entity.ResourceEntity;
import com.github.ryuunami.momo.gateway.entity.RoleEntity;
import com.github.ryuunami.momo.gateway.entity.RoleResourceEntity;
import com.github.ryuunami.momo.gateway.model.RoleResourceModel;
import com.github.ryuunami.momo.gateway.repository.executor.RoleResourceExecutor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.relational.core.query.Query;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * 角色资源关联 Executor 实现类
 */
public class RoleResourceExecutorImpl
        extends BaseExecutorImpl<RoleResourceEntity>
        implements RoleResourceExecutor {

    private final R2dbcEntityTemplate r2dbcEntityTemplate;

    public RoleResourceExecutorImpl(R2dbcEntityTemplate r2dbcEntityTemplate) {
        super(r2dbcEntityTemplate);
        this.r2dbcEntityTemplate = r2dbcEntityTemplate;
    }

    @Override
    public Flux<RoleResourceModel> getResourceAndRole() {
        // 1. 查询所有启用的角色，收集为 Map<roleId, roleCode>
        Mono<Map<String, String>> roleMapMono = r2dbcEntityTemplate.select(RoleEntity.class)
                .matching(Query.query(Criteria.where("enable").is("1")))
                .all()
                .filter(role -> role.getRoleCode() != null && !role.getRoleCode().isBlank())
                .collectMap(RoleEntity::getRoleId, RoleEntity::getRoleCode);

        // 2. 查询所有启用的 API 资源且 resourceUri 有效，收集为 Map<resourceId, resourceUri>
        Mono<Map<String, String>> resourceMapMono = r2dbcEntityTemplate.select(ResourceEntity.class)
                .matching(Query.query(Criteria.where("enable").is("1")
                        .and("resourceType").is("API")))
                .all()
                .filter(res -> res.getResourceUri() != null && res.getResourceUri().trim().length() > 1)
                .collectMap(ResourceEntity::getResourceId, ResourceEntity::getResourceUri);

        // 3. 联合查询角色资源关联并组装为 RoleResourceModel
        return Mono.zip(roleMapMono, resourceMapMono)
                .flatMapMany(tuple -> {
                    Map<String, String> roleMap = tuple.getT1();
                    Map<String, String> resourceMap = tuple.getT2();

                    if (roleMap.isEmpty() || resourceMap.isEmpty()) {
                        return Flux.empty();
                    }

                    Criteria criteria = Criteria.where("roleId").in(roleMap.keySet())
                            .and("resourceId").in(resourceMap.keySet());

                    return r2dbcEntityTemplate.select(RoleResourceEntity.class)
                            .matching(Query.query(criteria))
                            .all()
                            .map(rel -> new RoleResourceModel(
                                    resourceMap.get(rel.getResourceId()),
                                    roleMap.get(rel.getRoleId())
                            ))
                            .filter(model -> model.getUrl() != null && model.getRole() != null)
                            .distinct();
                });
    }

}

