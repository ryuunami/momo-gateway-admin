package com.github.ryuunami.momo.auth.service;

import com.github.ryuunami.momo.model.vo.UserPasswordChangeVo;
import com.github.ryuunami.momo.model.vo.UserPasswordResetVo;
import com.github.ryuunami.momo.model.vo.UserVo;
import com.github.ryuunami.momo.model.vo.search.UserPageSearch;
import com.github.ryuunami.momo.model.vo.search.UserSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 用户服务接口
 *
 * @author ryuunami
 */
public interface UserService {

    /**
     * 根据用户ID获取用户信息
     *
     * @param id 用户ID
     * @return 用户详情 VO
     */
    UserVo getUserById(String id);

    /**
     * 获取用户分页列表
     *
     * @param search 用户分页查询条件
     * @return 用户分页数据模型
     */
    PagedModel<UserVo> getUserPage(UserPageSearch search);

    /**
     * 根据条件获取用户列表
     *
     * @param search 用户查询条件
     * @return 用户列表
     */
    List<UserVo> getUsers(UserSearch search);

    /**
     * 新增用户
     *
     * @param user 待新增的用户信息 VO
     * @return 新增成功后的用户信息 VO
     */
    UserVo addUser(UserVo user);

    /**
     * 更新/保存用户信息
     *
     * @param user 待更新的用户信息 VO
     */
    void saveUser(UserVo user);

    /**
     * 根据用户ID删除用户
     *
     * @param id 待删除的用户ID
     */
    void deleteUser(String id);

    /**
     * 修改用户密码（用户自主修改，需校验原密码）
     *
     * @param changeVo 修改密码 VO
     */
    void changePassword(UserPasswordChangeVo changeVo);

    /**
     * 重置用户密码（管理员重置）
     *
     * @param resetVo 重置密码 VO
     */
    void resetPassword(UserPasswordResetVo resetVo);

    /**
     * 根据用户ID获取已分配的角色ID列表
     *
     * @param userId 用户ID
     * @return 角色ID列表
     */
    List<String> getRoleIdsByUserId(String userId);

    /**
     * 保存/更新用户分配的角色
     *
     * @param userId  用户ID
     * @param roleIds 角色ID列表
     */
    void saveUserRoles(String userId, List<String> roleIds);

    /**
     * 启用/停用用户
     *
     * @param id     用户ID
     * @param enable 启用状态：1-启用，0-停用
     */
    void changeUserEnable(String id, String enable);

}
