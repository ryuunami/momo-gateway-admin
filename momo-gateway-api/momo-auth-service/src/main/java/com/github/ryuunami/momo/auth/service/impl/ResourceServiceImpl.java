package com.github.ryuunami.momo.auth.service.impl;

import com.github.ryuunami.momo.auth.service.ResourceService;
import com.github.ryuunami.momo.common.exception.CommonConflictException;
import com.github.ryuunami.momo.common.exception.CommonResourceNotFoundException;
import com.github.ryuunami.momo.common.utils.UuidUtil;
import com.github.ryuunami.momo.model.entity.QRoleResourceEntity;
import com.github.ryuunami.momo.model.entity.ResourceEntity;
import com.github.ryuunami.momo.model.mapper.ResourceMapper;
import com.github.ryuunami.momo.model.repository.ResourceRepository;
import com.github.ryuunami.momo.model.repository.RoleResourceRepository;
import com.github.ryuunami.momo.model.vo.ResourceVo;
import com.github.ryuunami.momo.model.vo.TreeListVo;
import com.github.ryuunami.momo.model.vo.search.ResourcePageSearch;
import com.github.ryuunami.momo.model.vo.search.ResourceSearch;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 资源服务
 *
 * @author ryuunami
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResourceServiceImpl implements ResourceService {

    private final ResourceRepository resourceRepository;
    private final JPAQueryFactory jpaQueryFactory;
    private final RoleResourceRepository roleResourceRepository;

    @Override
    public ResourceVo getResourceById(String id) {
        return resourceRepository.findById(id)
                .map(ResourceMapper.INSTANCE::toVO)
                .orElseThrow(() -> new CommonResourceNotFoundException("资源不存在"));
    }

    @Override
    public PagedModel<ResourceVo> getResourcePage(ResourcePageSearch search) {
        return resourceRepository.queryResourcePage(search);
    }

    @Override
    public List<ResourceVo> getResources(ResourceSearch search) {
        return resourceRepository.queryResources(search);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResourceVo addResource(ResourceVo resource) {
        if (StringUtils.hasText(resource.getClientId()) && StringUtils.hasText(resource.getResourceName()) &&
                resourceRepository.existsByClientIdAndResourceName(resource.getClientId(), resource.getResourceName())) {
            throw new CommonConflictException("该客户端下资源名称已存在");
        }

        // 校验父节点是否存在（非顶级根节点）
        if (StringUtils.hasText(resource.getParentId()) && !"0".equals(resource.getParentId())) {
            if (!resourceRepository.existsById(resource.getParentId())) {
                throw new CommonResourceNotFoundException("父级资源不存在");
            }
        } else {
            resource.setParentId("0");
        }

        resource.setResourceId(UuidUtil.get32UUID());
        ResourceEntity entity = ResourceMapper.INSTANCE.toEntity(resource);
        if (!StringUtils.hasText(entity.getEnable())) {
            entity.setEnable("1");
        }

        ResourceEntity saved = resourceRepository.save(entity);
        return ResourceMapper.INSTANCE.toVO(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveResource(ResourceVo resource) {
        ResourceEntity entity = resourceRepository.findById(resource.getResourceId())
                .orElseThrow(() -> new CommonResourceNotFoundException("资源不存在"));

        String clientId = StringUtils.hasText(resource.getClientId()) ? resource.getClientId() : entity.getClientId();
        if (StringUtils.hasText(resource.getResourceName()) &&
                resourceRepository.existsByClientIdAndResourceNameAndResourceIdNot(clientId, resource.getResourceName(), resource.getResourceId())) {
            throw new CommonConflictException("该客户端下资源名称已存在");
        }

        if (StringUtils.hasText(resource.getParentId()) && !"0".equals(resource.getParentId())) {
            if (!resourceRepository.existsById(resource.getParentId())) {
                throw new CommonResourceNotFoundException("父级资源不存在");
            }
        }

        ResourceMapper.INSTANCE.updateEntity(resource, entity);
        resourceRepository.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteResource(String id) {
        ResourceEntity entity = resourceRepository.findById(id)
                .orElseThrow(() -> new CommonResourceNotFoundException("资源不存在"));

        if (resourceRepository.existsByParentId(entity.getResourceId())) {
            throw new CommonConflictException("存在子资源，无法删除");
        }

        // 删除角色资源
        roleResourceRepository.deleteByResourceId(id);
        // 校验是否有角色绑定了该资源
//        QRoleResourceEntity roleResource = QRoleResourceEntity.roleResourceEntity;
//        boolean hasRole = jpaQueryFactory.selectOne()
//                .from(roleResource)
//                .where(roleResource.resourceId.eq(entity.getResourceId()))
//                .fetchFirst() != null;
//        if (hasRole) {
//            throw new CommonConflictException("资源已分配给角色，无法删除");
//        }

        resourceRepository.delete(entity);
    }

    @Override
    public List<TreeListVo> getResourceTree(String clientId) {
        return resourceRepository.queryResourceTree(clientId);
    }
}
