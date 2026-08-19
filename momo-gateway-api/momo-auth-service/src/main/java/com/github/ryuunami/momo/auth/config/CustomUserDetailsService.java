package com.github.ryuunami.momo.auth.config;

import com.github.ryuunami.momo.auth.model.UserInfo;
import com.github.ryuunami.momo.auth.service.UserInfoService;
import com.github.ryuunami.momo.model.entity.ResourceEntity;
import com.github.ryuunami.momo.model.entity.RoleEntity;
import com.github.ryuunami.momo.model.utils.AuthCode;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 自定义用户信息服务类
 *
 * @author ryuunami
 */
@Component
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserInfoService userInfoService;
    private final RequestCache requestCache = new HttpSessionRequestCache();

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 尝试从当前 HTTP 上下文或 Spring Security 的 SavedRequest 提取 clientId
        String clientId = resolveClientIdFromCurrentRequest();
        return loadUserByUsername(username, clientId);
    }

    public UserDetails loadUserByUsername(String username, String clientId) throws UsernameNotFoundException {
        UserInfo userInfo = userInfoService.getUserInfo(username);
        if (userInfo == null) {
            throw new UsernameNotFoundException("未找到用户信息: " + username);
        }

        // 根据 userId 及 clientId 取得角色信息
        List<RoleEntity> roles;
        if (StringUtils.hasText(clientId)) {
            roles = userInfoService.getRolesByUserIdAndClientId(userInfo.getUserId(), clientId);
        } else {
            roles = userInfoService.getRolesByUserId(userInfo.getUserId());
        }

        Set<GrantedAuthority> authorities = roles.stream()
                .map(v -> new SimpleGrantedAuthority(v.getRoleCode()))
                .collect(Collectors.toSet());
        userInfo.setAuthorities(authorities);

        return userInfo;
    }

    /**
     * 从当前请求上下文或 Spring Security 缓存的 SavedRequest (/oauth2/authorize?client_id=xxx) 中提取 clientId
     */
    private String resolveClientIdFromCurrentRequest() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return null;
            }
            HttpServletRequest request = attributes.getRequest();

            // 1. 尝试直接从请求参数获取 client_id（如 /login?client_id=xxx 或表单隐藏域）
            String clientId = request.getParameter("client_id");
            if (StringUtils.hasText(clientId)) {
                return clientId;
            }

            // 2. 从重定向前缓存的 SavedRequest (/oauth2/authorize?client_id=xxx) 中提取
            SavedRequest savedRequest = this.requestCache.getRequest(request, null);
            if (savedRequest != null) {
                String[] clientIds = savedRequest.getParameterValues("client_id");
                if (clientIds != null && clientIds.length > 0 && StringUtils.hasText(clientIds[0])) {
                    return clientIds[0];
                }
            }
        } catch (Exception ignored) {
            // 非 Web 线程或获取异常时静默忽略
        }
        return null;
    }

    public List<RoleEntity> getRolesByUserId(String userId, String clientId) {
        return userInfoService.getRolesByUserIdAndClientId(userId, clientId);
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
        // 取得角色信息：优先从 Token Claims 中的 authorities (Set/List 结构) 提取 role_code 并查询
        List<RoleEntity> roles;
        Object authoritiesObj = claimMap.get("authorities");
        List<String> roleCodes = new ArrayList<>();
        if (authoritiesObj instanceof Collection<?> collection) {
            for (Object item : collection) {
                if (item != null && !item.toString().isBlank()) {
                    roleCodes.add(item.toString());
                }
            }
        }

        if (!roleCodes.isEmpty()) {
            roles = userInfoService.getRolesByRoleCodeIn(roleCodes);
        } else {
            // 兜底：如果 authorities 为空，使用 userId 取得
            String userId = claimMap.get("id") != null ? claimMap.get("id").toString() : "";
            Object audObj = claimMap.get("aud");
            String clientId = (audObj instanceof List<?> audList && !audList.isEmpty()) ? audList.getFirst().toString() : null;
            roles = getRolesByUserId(userId, clientId);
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
