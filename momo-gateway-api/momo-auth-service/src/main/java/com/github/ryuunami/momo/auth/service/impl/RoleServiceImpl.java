package com.github.ryuunami.momo.auth.service.impl;

import com.github.ryuunami.momo.auth.service.RoleService;
import com.github.ryuunami.momo.common.exception.CommonConflictException;
import com.github.ryuunami.momo.common.exception.CommonResourceNotFoundException;
import com.github.ryuunami.momo.common.utils.UuidUtil;
import com.github.ryuunami.momo.model.entity.QRoleResourceEntity;
import com.github.ryuunami.momo.model.entity.QUserRoleEntity;
import com.github.ryuunami.momo.model.entity.ResourceEntity;
import com.github.ryuunami.momo.model.entity.RoleEntity;
import com.github.ryuunami.momo.model.entity.RoleResourceEntity;
import com.github.ryuunami.momo.model.mapper.RoleMapper;
import com.github.ryuunami.momo.model.repository.ResourceRepository;
import com.github.ryuunami.momo.model.repository.RoleRepository;
import com.github.ryuunami.momo.model.repository.RoleResourceRepository;
import com.github.ryuunami.momo.model.vo.RoleTidyVo;
import com.github.ryuunami.momo.model.vo.RoleVo;
import com.github.ryuunami.momo.model.vo.search.RolePageSearch;
import com.github.ryuunami.momo.model.vo.search.RoleSearch;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 角色服务
 *
 * @author ryuunami
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final RoleResourceRepository roleResourceRepository;
    private final ResourceRepository resourceRepository;
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public RoleVo getRoleById(String id) {
        return roleRepository.findById(id)
                .map(RoleMapper.INSTANCE::toVO)
                .orElseThrow(() -> new CommonResourceNotFoundException("角色不存在"));
    }

    @Override
    public PagedModel<RoleVo> getRolePage(RolePageSearch search) {
        return roleRepository.queryRolePage(search);
    }

    @Override
    public List<RoleVo> getRoles(RoleSearch search) {
        return roleRepository.queryRoles(search);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoleVo addRole(RoleVo role) {
        if (roleRepository.existsByRoleCode(role.getRoleCode())) {
            throw new CommonConflictException("角色代码已存在");
        }

        role.setRoleId(UuidUtil.get32UUID());
        RoleEntity entity = RoleMapper.INSTANCE.toEntity(role);
        if (!StringUtils.hasText(entity.getEnable())) {
            entity.setEnable("1");
        }
        if (!StringUtils.hasText(entity.getIsPublic())) {
            entity.setIsPublic("0");
        }

        RoleEntity saved = roleRepository.save(entity);
        return RoleMapper.INSTANCE.toVO(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRole(RoleVo role) {
        RoleEntity entity = roleRepository.findById(role.getRoleId())
                .orElseThrow(() -> new CommonResourceNotFoundException("角色不存在"));

        if (StringUtils.hasText(role.getRoleCode()) &&
                roleRepository.existsByRoleCodeAndRoleIdNot(role.getRoleCode(), role.getRoleId())) {
            throw new CommonConflictException("角色代码已被其他角色使用");
        }

        RoleMapper.INSTANCE.updateEntity(role, entity);
        roleRepository.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(String id) {
        RoleEntity entity = roleRepository.findById(id)
                .orElseThrow(() -> new CommonResourceNotFoundException("角色不存在"));

        // 校验是否有用户绑定了该角色
        QUserRoleEntity userRole = QUserRoleEntity.userRoleEntity;
        boolean hasUser = jpaQueryFactory.selectOne()
                .from(userRole)
                .where(userRole.roleId.eq(entity.getRoleId()))
                .fetchFirst() != null;
        if (hasUser) {
            throw new CommonConflictException("角色下存在已关联的用户，无法删除");
        }

        // 校验是否有资源权限绑定了该角色
        QRoleResourceEntity roleResource = QRoleResourceEntity.roleResourceEntity;
        boolean hasResource = jpaQueryFactory.selectOne()
                .from(roleResource)
                .where(roleResource.roleId.eq(entity.getRoleId()))
                .fetchFirst() != null;
        if (hasResource) {
            throw new CommonConflictException("角色下存在已分配的资源权限，无法删除");
        }

        roleRepository.delete(entity);
    }

    @Override
    public List<RoleTidyVo> getAllRoleTidy() {
        return roleRepository.queryAllRoleTidy();
    }

    @Override
    public List<RoleTidyVo> getRoleTidysByUserId(String userId) {
        return roleRepository.queryRoleTidysByUserId(userId);
    }

    @Override
    public List<String> getResourceIdsByRoleId(String roleId) {
        RoleEntity role = roleRepository.findById(roleId)
                .orElseThrow(() -> new CommonResourceNotFoundException("角色不存在"));

        List<String> roleResourceIds = roleResourceRepository.findByRoleId(roleId).stream()
                .map(RoleResourceEntity::getResourceId)
                .toList();
        if (roleResourceIds.isEmpty()) {
            return List.of();
        }

        // 查询所有资源，收集所有非叶子节点（即作为其他资源 parentId 出现的节点）
        List<ResourceEntity> allResources = resourceRepository.findAll();

        Set<String> parentIdSet = allResources.stream()
                .map(ResourceEntity::getParentId)
                .filter(StringUtils::hasText)
                .collect(Collectors.toSet());

        // 仅返回叶子节点 ID，避免前端树形组件回显时导致整棵子树被自动全选
        return roleResourceIds.stream()
                .filter(id -> !parentIdSet.contains(id))
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRoleResources(String roleId, List<String> resourceIds) {
        if (!roleRepository.existsById(roleId)) {
            throw new CommonResourceNotFoundException("角色不存在");
        }

        // 1. 删除旧的资源关联
        roleResourceRepository.deleteByRoleId(roleId);

        if (resourceIds == null || resourceIds.isEmpty()) {
            return;
        }

        // 2. 加载全部资源并构建内存索引
        List<ResourceEntity> allResources = resourceRepository.findAll();
        Map<String, ResourceEntity> resourceMap = allResources.stream()
                .collect(Collectors.toMap(ResourceEntity::getResourceId, r -> r, (r1, r2) -> r1));

        // 3. 向上递归回溯所有被选中节点的父级节点 ID
        Set<String> fullResourceIds = new HashSet<>();
        for (String resId : resourceIds) {
            if (!StringUtils.hasText(resId)) {
                continue;
            }
            String currentId = resId;
            while (StringUtils.hasText(currentId) && !"0".equals(currentId) && !fullResourceIds.contains(currentId)) {
                fullResourceIds.add(currentId);
                ResourceEntity currentRes = resourceMap.get(currentId);
                if (currentRes != null) {
                    currentId = currentRes.getParentId();
                } else {
                    break;
                }
            }
        }

        // 4. 批量保存完整的资源权限（包含叶子节点及其所有祖先目录节点）
        List<RoleResourceEntity> roleResources = fullResourceIds.stream()
                .map(resId -> {
                    RoleResourceEntity roleResource = new RoleResourceEntity();
                    roleResource.setRoleResourceId(UuidUtil.get32UUID());
                    roleResource.setRoleId(roleId);
                    roleResource.setResourceId(resId);
                    return roleResource;
                })
                .toList();
        roleResourceRepository.saveAll(roleResources);
    }
}
