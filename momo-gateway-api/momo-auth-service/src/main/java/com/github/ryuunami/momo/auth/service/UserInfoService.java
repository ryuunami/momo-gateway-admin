package com.github.ryuunami.momo.auth.service;




import com.github.ryuunami.momo.auth.model.UserInfo;
import com.github.ryuunami.momo.model.entity.ResourceEntity;
import com.github.ryuunami.momo.model.entity.RoleEntity;

import java.util.List;

/**
 * 用户信息服务
 *
 * @author ryuunami
 */
public interface UserInfoService {

    UserInfo getUserInfo(String loginId);

    List<RoleEntity> getRolesByUserId(String userId);

    List<RoleEntity> getRolesByUserIdAndClientId(String userId, String clientId);

    List<ResourceEntity> getResourcesByRoleIds(List<String> roleIds, String clientId);

    List<RoleEntity> getRolesByRoleCodeIn(List<String> roleCodes);
}
