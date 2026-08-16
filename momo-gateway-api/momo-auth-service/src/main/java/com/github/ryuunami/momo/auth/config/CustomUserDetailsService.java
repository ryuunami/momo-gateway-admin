package com.github.ryuunami.momo.auth.config;

import com.github.ryuunami.momo.auth.model.UserInfo;
import com.github.ryuunami.momo.auth.service.UserInfoService;
import com.github.ryuunami.momo.model.entity.ResourceEntity;
import com.github.ryuunami.momo.model.entity.RoleEntity;
import com.github.ryuunami.momo.model.utils.AuthCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 自定义用户信息服务类
 *
 * @author ryuunami
 */
@Component
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {


    private final


    UserInfoService userInfoService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserInfo userInfo = userInfoService.getUserInfo(username);
        return userInfo;
    }

    public List<RoleEntity> getRolesByUserId(String userId) {
        return userInfoService.getRolesByUserId(userId);
    }


    /**
     * UserInfo端点
     *
     * @param claimMap
     * @return org.springframework.security.oauth2.core.oidc.OidcUserInfo
     * @author ryuunami
     * @apiNote 这里处理下返回信息
     * 增加UserInfo详细信息
     * 1、角色信息（判断claim中是否存在，存在则直接用code取得），ID，代码、名称，ID不返回
     * 2、权限信息（判断claim中是否存在，存在则直接用code取得），ID，代码、名称，ID不返回
     * 3、资源信息（可访问的资源信息，使用权限ID取得），菜单资源、许可访问资源（考虑是否在score中配置） score：userinfo.menu，userinfo.permission
     * @since 2023/10/10 8:45
     */
    public OidcUserInfo buildUserInfo(Map<String, Object> claimMap) {
        OidcUserInfo.Builder claim = OidcUserInfo.builder()
                .claim("userId", claimMap.get("id"))
                .claim("userName", claimMap.get("realName"))
                .claim("loginId", claimMap.get("sub"))
                .claim("organ", claimMap.get("organ"));
        // 判断score中是否有token.role，有则直接用，没有则取得
        List<String> scope;
        if (claimMap.get("scope") instanceof ArrayList) {
            scope = (ArrayList<String>) claimMap.get("scope");
        } else {
            scope = new ArrayList<>();
        }
        // 取得角色信息
        List<RoleEntity> roles;
        if (scope.contains("token.role")) {
            String role = claimMap.get("role") == null ? "" : claimMap.get("role").toString();
            if (!"".equals(role)) {
                roles = userInfoService.getRolesByRoleCodeIn(Arrays.asList(role.split(",")));
            } else {
                roles = new ArrayList<>();
            }
        } else { // 用userId取得
            roles = getRolesByUserId(claimMap.get("id").toString());
        }
        List<Map<String, String>> roleList = roles.stream()
                .map(v -> Map.of("roleName", v.getRoleName(), "roleCode", v.getRoleCode())).toList();
        claim.claim("role", roleList);
        // 判断资源取得
        if (scope.contains("userinfo.menu") || scope.contains("userinfo.permission")) {
            List<String> aud;
            if (claimMap.get("aud") instanceof ArrayList) {
                aud = (ArrayList<String>) claimMap.get("aud");
                if (!aud.isEmpty()) {
                    String clientId = aud.getFirst();
                    List<ResourceEntity> resourceList = userInfoService.getResourcesByRoleIds(
                            roles.stream().map(RoleEntity::getRoleId).toList()
                            , clientId);
                    if (scope.contains("userinfo.menu")) {
                        claim.claim("menu",
                                resourceList.stream()
                                        .filter(v -> AuthCode.RESOURCE_TYPE_MENU.eq(v.getResourceType()))
                                        .map(v -> Map.of("menuId", v.getResourceId(),
                                                "menuName", v.getResourceName(),
                                                "parentId", v.getParentId(),
                                                "menuUrl", v.getResourceUri() == null ? "" : v.getResourceUri(),
                                                "menuIcon", v.getResourceIcon() == null ? "" : v.getResourceIcon(),
                                                "orderNum", v.getOrderNum() == null ? 0 : v.getOrderNum())
                                        ).toList());
                    }
                    if (scope.contains("userinfo.url")) {
                        claim.claim("url",
                                resourceList.stream().filter(v -> AuthCode.RESOURCE_TYPE_URL.eq(v.getResourceType()))
                                        .map(v -> Map.of("permissionId", v.getResourceId(),
                                                "permissionName", v.getResourceName(),
                                                "parentId", v.getParentId(),
                                                "permissionUrl", v.getResourceUri() == null ? "" : v.getResourceUri(),
                                                "orderNum", v.getOrderNum() == null ? 0 : v.getOrderNum())
                                        ).toList());
                    }
                    if (scope.contains("userinfo.button")) {
                        claim.claim("button",
                                resourceList.stream().filter(v -> AuthCode.RESOURCE_TYPE_BUTTON.eq(v.getResourceType()))
                                        .map(v -> Map.of("permissionId", v.getResourceId(),
                                                "permissionName", v.getResourceName(),
                                                "parentId", v.getParentId(),
                                                "permissionUrl", v.getResourceUri() == null ? "" : v.getResourceUri(),
                                                "orderNum", v.getOrderNum() == null ? 0 : v.getOrderNum())
                                        ).toList());
                    }
                }
            }
        }
        return claim.build();
    }

}
