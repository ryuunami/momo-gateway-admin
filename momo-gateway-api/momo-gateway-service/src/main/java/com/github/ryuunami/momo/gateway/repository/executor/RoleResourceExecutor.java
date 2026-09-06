package com.github.ryuunami.momo.gateway.repository.executor;

import com.github.ryuunami.momo.gateway.entity.RoleResourceEntity;
import com.github.ryuunami.momo.gateway.model.RoleResourceModel;
import reactor.core.publisher.Flux;

/**
 * 角色资源关联 Executor 接口类
 */
public interface RoleResourceExecutor extends BaseExecutor<RoleResourceEntity> {

    /**
     * 查询角色代码和 API 路径资源的对应关系
     *
     * @return 角色资源模型列表
     */
    Flux<RoleResourceModel> getResourceAndRole();

}

