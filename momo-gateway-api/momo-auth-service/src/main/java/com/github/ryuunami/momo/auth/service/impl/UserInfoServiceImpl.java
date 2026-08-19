package com.github.ryuunami.momo.auth.service.impl;

import com.github.ryuunami.momo.auth.model.OrganInfo;
import com.github.ryuunami.momo.auth.model.UserInfo;
import com.github.ryuunami.momo.auth.service.UserInfoService;
import com.github.ryuunami.momo.model.entity.OrganizationEntity;
import com.github.ryuunami.momo.model.entity.ResourceEntity;
import com.github.ryuunami.momo.model.entity.RoleEntity;
import com.github.ryuunami.momo.model.entity.UserEntity;
import com.github.ryuunami.momo.model.repository.OrganizationRepository;
import com.github.ryuunami.momo.model.repository.ResourceRepository;
import com.github.ryuunami.momo.model.repository.RoleRepository;
import com.github.ryuunami.momo.model.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户信息服务
 *
 * @author ryuunami
 */
@Service
@RequiredArgsConstructor
public class UserInfoServiceImpl implements UserInfoService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final OrganizationRepository organizationRepository;
    private final ResourceRepository resourceRepository;

    @Override
    public UserInfo getUserInfo(String loginId) {
        UserEntity user = userRepository.findFirstByLoginId(loginId)
                .orElseThrow(() -> new UsernameNotFoundException("未找到用户信息"));
        OrganizationEntity organ = organizationRepository.findById(user.getOrgId())
                .orElseThrow(() -> new UsernameNotFoundException("未找到用户机构信息"));
        List<RoleEntity> roles = roleRepository.queryRolesByUserId(user.getUserId());
        OrganInfo organInfo = OrganInfo.builder()
                .organId(organ.getOrgId())
                .organCode(organ.getOrgCode())
                .organName(organ.getOrgName())
                .organKind(organ.getOrgKind())
                .build();
        return UserInfo.builder()
                .userId(user.getUserId())
                .username(user.getLoginId())
                .realName(user.getUserName())
                .organ(organInfo)
                .password(user.getPassword())
                .enabled("1".equals(user.getEnable()))
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .authorities(roles.stream().map(role ->
                        new SimpleGrantedAuthority(role.getRoleCode())).collect(Collectors.toSet()))
                .build();
    }

    @Override
    public List<RoleEntity> getRolesByUserId(String userId) {
        return roleRepository.queryRolesByUserId(userId);
    }

    @Override
    public List<RoleEntity> getRolesByUserIdAndClientId(String userId, String clientId) {
        return roleRepository.queryRolesByUserIdAndClientId(userId, clientId);
    }

    @Override
    public List<ResourceEntity> getResourcesByRoleIds(List<String> roleIds, String clientId) {
        return resourceRepository.getResourcesByRoleIds(roleIds, clientId);
    }

    @Override
    public List<RoleEntity> getRolesByRoleCodeIn(List<String> roleCodes) {
        return roleRepository.findByRoleCodeIn(roleCodes);
    }
}
