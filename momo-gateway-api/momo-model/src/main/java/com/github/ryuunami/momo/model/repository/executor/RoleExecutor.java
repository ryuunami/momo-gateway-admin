package com.github.ryuunami.momo.model.repository.executor;

import com.github.ryuunami.momo.model.entity.RoleEntity;
import com.github.ryuunami.momo.model.vo.RoleVo;

import java.util.List;

/**
 * 角色 Executor 接口类
 */
public interface RoleExecutor {

    List<RoleEntity> queryRolesByUserId(String userId);

    List<RoleEntity> queryRolesByUserIdAndClientId(String userId, String clientId);
}
