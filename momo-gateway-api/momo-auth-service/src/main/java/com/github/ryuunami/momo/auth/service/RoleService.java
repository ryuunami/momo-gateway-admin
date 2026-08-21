package com.github.ryuunami.momo.auth.service;

import com.github.ryuunami.momo.model.vo.RoleTidyVo;
import com.github.ryuunami.momo.model.vo.RoleVo;
import com.github.ryuunami.momo.model.vo.search.RolePageSearch;
import com.github.ryuunami.momo.model.vo.search.RoleSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 角色服务接口
 *
 * @author ryuunami
 */
public interface RoleService {

    /**
     * 根据角色ID获取角色信息
     *
     * @param id 角色ID
     * @return 角色详情 VO
     */
    RoleVo getRoleById(String id);

    /**
     * 获取角色分页列表
     *
     * @param search 角色分页查询条件
     * @return 角色分页数据模型
     */
    PagedModel<RoleVo> getRolePage(RolePageSearch search);

    /**
     * 根据条件获取角色列表
     *
     * @param search 角色查询条件
     * @return 角色列表
     */
    List<RoleVo> getRoles(RoleSearch search);

    /**
     * 新增角色
     *
     * @param role 待新增的角色信息 VO
     * @return 新增成功后的角色信息 VO
     */
    RoleVo addRole(RoleVo role);

    /**
     * 更新/保存角色信息
     *
     * @param role 待更新的角色信息 VO
     */
    void saveRole(RoleVo role);

    /**
     * 根据角色ID删除角色
     *
     * @param id 待删除的角色ID
     */
    void deleteRole(String id);

    /**
     * 获取全部精简角色列表（供用户分配角色使用）
     *
     * @return 精简角色列表
     */
    List<RoleTidyVo> getAllRoleTidy();

    /**
     * 根据用户ID获取角色精简列表
     *
     * @param userId 用户ID
     * @return 精简角色列表
     */
    List<RoleTidyVo> getRoleTidysByUserId(String userId);

    /**
     * 根据角色ID获取已分配的资源ID列表
     *
     * @param roleId 角色ID
     * @return 资源ID列表
     */
    List<String> getResourceIdsByRoleId(String roleId);

    /**
     * 保存/更新角色分配的资源
     *
     * @param roleId      角色ID
     * @param resourceIds 资源ID列表
     */
    void saveRoleResources(String roleId, List<String> resourceIds);

}
