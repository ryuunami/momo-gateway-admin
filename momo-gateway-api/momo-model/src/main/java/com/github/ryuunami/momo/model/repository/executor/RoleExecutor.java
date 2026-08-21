package com.github.ryuunami.momo.model.repository.executor;

import com.github.ryuunami.momo.model.entity.RoleEntity;
import com.github.ryuunami.momo.model.vo.RoleTidyVo;
import com.github.ryuunami.momo.model.vo.RoleVo;
import com.github.ryuunami.momo.model.vo.search.RolePageSearch;
import com.github.ryuunami.momo.model.vo.search.RoleSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 角色 Executor 接口类
 */
public interface RoleExecutor {

    /**
     * 分页查询角色信息
     *
     * @param search 角色分页查询条件
     * @return 角色分页数据
     */
    PagedModel<RoleVo> queryRolePage(RolePageSearch search);

    /**
     * 查询角色列表
     *
     * @param search 角色查询条件
     * @return 角色列表
     */
    List<RoleVo> queryRoles(RoleSearch search);

    /**
     * 根据用户ID查询角色列表
     *
     * @param userId 用户ID
     * @return 角色实体列表
     */
    List<RoleEntity> queryRolesByUserId(String userId);

    /**
     * 根据用户ID和客户端ID查询角色列表
     *
     * @param userId 用户ID
     * @param clientId 客户端ID
     * @return 角色实体列表
     */
    List<RoleEntity> queryRolesByUserIdAndClientId(String userId, String clientId);

    /**
     * 查询全部精简角色列表（用于用户分配角色）
     *
     * @return 精简角色列表
     */
    List<RoleTidyVo> queryAllRoleTidy();

    /**
     * 根据用户ID查询角色精简列表
     *
     * @param userId 用户ID
     * @return 精简角色列表
     */
    List<RoleTidyVo> queryRoleTidysByUserId(String userId);
}
