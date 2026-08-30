package com.github.ryuunami.momo.auth.service.impl;

import com.github.ryuunami.momo.auth.service.UserService;
import com.github.ryuunami.momo.common.exception.CommonBadRequestException;
import com.github.ryuunami.momo.common.exception.CommonConflictException;
import com.github.ryuunami.momo.common.exception.CommonResourceNotFoundException;
import com.github.ryuunami.momo.common.utils.UuidUtil;
import com.github.ryuunami.momo.model.entity.OrganizationEntity;
import com.github.ryuunami.momo.model.entity.UserEntity;
import com.github.ryuunami.momo.model.mapper.UserMapper;
import com.github.ryuunami.momo.model.entity.UserRoleEntity;
import com.github.ryuunami.momo.model.repository.OrganizationRepository;
import com.github.ryuunami.momo.model.repository.UserRepository;
import com.github.ryuunami.momo.model.repository.UserRoleRepository;
import com.github.ryuunami.momo.model.vo.UserPasswordChangeVo;
import com.github.ryuunami.momo.model.vo.UserPasswordResetVo;
import com.github.ryuunami.momo.model.vo.UserVo;
import com.github.ryuunami.momo.model.vo.search.UserPageSearch;
import com.github.ryuunami.momo.model.vo.search.UserSearch;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.web.PagedModel;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户服务
 *
 * @author ryuunami
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserVo getUserById(String id) {
        return userRepository.findById(id)
                .map(UserMapper.INSTANCE::toVO)
                .map(this::maskPassword)
                .orElseThrow(() -> new CommonResourceNotFoundException("用户不存在"));
    }

    @Override
    public PagedModel<UserVo> getUserPage(UserPageSearch search) {
        PagedModel<UserVo> page = userRepository.queryUserPage(search);
        // 父级单位取得
        List<String> parentUnitIds = page.getContent().stream().map(UserVo::getParentUnit).toList();
        List<OrganizationEntity> parentUnits = organizationRepository.findByOrgIdIn(parentUnitIds);
        if (parentUnits != null && !parentUnits.isEmpty()) {
            Map<String, String> unitMap = parentUnits.stream()
                    .collect(Collectors.toMap(
                            OrganizationEntity::getOrgId,
                            OrganizationEntity::getOrgName,
                            (k1, _) -> k1));
            page.getContent().forEach(v -> v.setParentUnitName(unitMap.get(v.getParentUnit())));
        }
        return page;
    }

    @Override
    public List<UserVo> getUsers(UserSearch search) {
        List<UserVo> users = userRepository.queryUsers(search);
        users.forEach(this::maskPassword);
        return users;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVo addUser(UserVo user) {
        if (userRepository.existsByLoginId(user.getLoginId())) {
            throw new CommonConflictException("登录账号已存在");
        }
        if (StringUtils.hasText(user.getOrgId()) && !organizationRepository.existsById(user.getOrgId())) {
            throw new CommonResourceNotFoundException("所属机构不存在");
        }

        user.setUserId(UuidUtil.get32UUID());
        String rawPassword = StringUtils.hasText(user.getPassword()) ? user.getPassword() : "123456";

        UserEntity entity = UserMapper.INSTANCE.toEntity(user);
        entity.setPassword(passwordEncoder.encode(rawPassword));
        entity.setPasswordModifyTime(LocalDateTime.now());
        if (!StringUtils.hasText(entity.getEnable())) {
            entity.setEnable("1");
        }

        UserEntity saved = userRepository.save(entity);
        UserVo resultVo = UserMapper.INSTANCE.toVO(saved);
        return maskPassword(resultVo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveUser(UserVo user) {
        UserEntity entity = userRepository.findById(user.getUserId())
                .orElseThrow(() -> new CommonResourceNotFoundException("用户不存在"));

        if (StringUtils.hasText(user.getLoginId()) &&
                userRepository.existsByLoginIdAndUserIdNot(user.getLoginId(), user.getUserId())) {
            throw new CommonConflictException("登录账号已被其他用户使用");
        }
        if (StringUtils.hasText(user.getOrgId()) && !organizationRepository.existsById(user.getOrgId())) {
            throw new CommonResourceNotFoundException("所属机构不存在");
        }

        UserMapper.INSTANCE.updateEntity(user, entity);
        userRepository.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(String id) {
        UserEntity entity = userRepository.findById(id)
                .orElseThrow(() -> new CommonResourceNotFoundException("用户不存在"));
        userRoleRepository.deleteByUserId(id);
        userRepository.delete(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(UserPasswordChangeVo changeVo) {
        UserEntity entity = userRepository.findById(changeVo.getUserId())
                .orElseThrow(() -> new CommonResourceNotFoundException("用户不存在"));

        if (!passwordEncoder.matches(changeVo.getOldPassword(), entity.getPassword())) {
            throw new CommonBadRequestException("原密码错误");
        }
        if (passwordEncoder.matches(changeVo.getNewPassword(), entity.getPassword())) {
            throw new CommonBadRequestException("新密码不能与原密码相同");
        }

        entity.setPassword(passwordEncoder.encode(changeVo.getNewPassword()));
        entity.setPasswordModifyTime(LocalDateTime.now());
        userRepository.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(UserPasswordResetVo resetVo) {
        UserEntity entity = userRepository.findById(resetVo.getUserId())
                .orElseThrow(() -> new CommonResourceNotFoundException("用户不存在"));

        entity.setPassword(passwordEncoder.encode(resetVo.getNewPassword()));
        entity.setPasswordModifyTime(LocalDateTime.now());
        userRepository.save(entity);
    }

    @Override
    public List<String> getRoleIdsByUserId(String userId) {
        if (!userRepository.existsById(userId)) {
            throw new CommonResourceNotFoundException("用户不存在");
        }
        return userRoleRepository.findByUserId(userId).stream()
                .map(UserRoleEntity::getRoleId)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveUserRoles(String userId, List<String> roleIds) {
        if (!userRepository.existsById(userId)) {
            throw new CommonResourceNotFoundException("用户不存在");
        }

        // 1. 删除旧的角色关联
        userRoleRepository.deleteByUserId(userId);

        // 2. 插入新的角色关联
        if (roleIds != null && !roleIds.isEmpty()) {
            List<UserRoleEntity> userRoles = roleIds.stream()
                    .distinct()
                    .filter(StringUtils::hasText)
                    .map(roleId -> {
                        UserRoleEntity userRole = new UserRoleEntity();
                        userRole.setUserRoleId(UuidUtil.get32UUID());
                        userRole.setUserId(userId);
                        userRole.setRoleId(roleId);
                        return userRole;
                    })
                    .toList();
            userRoleRepository.saveAll(userRoles);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeUserEnable(String id, String enable) {
        if (!"0".equals(enable) && !"1".equals(enable)) {
            throw new CommonBadRequestException("状态值不合法，启用为1，停用为0");
        }
        UserEntity entity = userRepository.findById(id)
                .orElseThrow(() -> new CommonResourceNotFoundException("用户不存在"));
        entity.setEnable(enable);
        userRepository.save(entity);
    }

    private UserVo maskPassword(UserVo vo) {
        if (vo != null) {
            vo.setPassword(null);
        }
        return vo;
    }
}
