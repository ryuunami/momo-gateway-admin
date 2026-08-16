package com.github.ryuunami.momo.model.repository.executor;

import com.github.ryuunami.momo.model.entity.ResourceEntity;
import com.github.ryuunami.momo.model.vo.ResourceVo;

import java.util.List;

/**
 * 业务系统资源 Executor 接口类
 */
public interface ResourceExecutor {

    /**
     * 通过角色去的资源
     * @param roleIds
     * @param clientId
     * @return
     */
    List<ResourceEntity> getResourcesByRoleIds(List<String> roleIds, String clientId);

}
