package com.github.ryuunami.momo.auth.service.impl;

import com.github.ryuunami.momo.auth.service.OrganizationService;
import com.github.ryuunami.momo.common.exception.CommonConflictException;
import com.github.ryuunami.momo.common.exception.CommonResourceNotFoundException;
import com.github.ryuunami.momo.common.utils.UuidUtil;
import com.github.ryuunami.momo.model.entity.OrganizationEntity;
import com.github.ryuunami.momo.model.mapper.OrganizationMapper;
import com.github.ryuunami.momo.model.repository.OrganizationRepository;
import com.github.ryuunami.momo.model.repository.UserRepository;
import com.github.ryuunami.momo.model.vo.AsyncTreeVo;
import com.github.ryuunami.momo.model.vo.OrganizationVo;
import com.github.ryuunami.momo.model.vo.TreeListVo;
import com.github.ryuunami.momo.model.vo.search.OrganizationPageSearch;
import com.github.ryuunami.momo.model.vo.search.OrganizationSearch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 组织机构服务
 *
 * @author ryuunami
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrganizationServiceImpl implements OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;

    @Override
    public OrganizationVo getOrganizationById(String id) {
        return organizationRepository.findById(id)
                .map(OrganizationMapper.INSTANCE::toVO)
                .orElseThrow(() -> new CommonResourceNotFoundException("机构不存在"));
    }

    @Override
    public PagedModel<OrganizationVo> getOrganizationPage(OrganizationPageSearch search) {
        return organizationRepository.queryOrganPage(search);
    }

    @Override
    public List<OrganizationVo> getOrganizations(OrganizationSearch search) {
        return organizationRepository.queryOrgans(search);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrganizationVo addOrganization(OrganizationVo organization) {
        organization.setOrgId(UuidUtil.get32UUID());
        OrganizationEntity entity = OrganizationMapper.INSTANCE.toEntity(organization);
        setOrganPathAndUnit(entity);
        OrganizationEntity saved = organizationRepository.save(entity);
        return OrganizationMapper.INSTANCE.toVO(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrganization(OrganizationVo organization) {
        OrganizationEntity entity = organizationRepository.findById(organization.getOrgId())
                .orElseThrow(() -> new CommonResourceNotFoundException("机构不存在"));

        OrganizationMapper.INSTANCE.updateEntity(organization, entity);
        setOrganPathAndUnit(entity);
        organizationRepository.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrganization(String id) {
        OrganizationEntity entity = organizationRepository.findById(id)
                .orElseThrow(() -> new CommonResourceNotFoundException("机构不存在"));

        if (organizationRepository.existsByParentId(entity.getOrgId())) {
            throw new CommonConflictException("存在子机构，无法删除");
        }
        if (userRepository.existsByOrgId(entity.getOrgId())) {
            throw new CommonConflictException("机构下存在用户，无法删除");
        }
        organizationRepository.delete(entity);
    }

    @Override
    public List<TreeListVo> getOrganizationTree() {
        return organizationRepository.queryOrganTree();
    }

    @Override
    public List<AsyncTreeVo> getAsyncOrganizationTree(String parentId) {
        return organizationRepository.queryOrganTreeAsync(parentId);
    }

    private void setOrganPathAndUnit(OrganizationEntity organ) {
        // 兼容 null、空字符串以及 "0" 作为顶级根节点
        if (organ.getParentId() == null || organ.getParentId().isBlank() || "0".equals(organ.getParentId())) {
            organ.setParentId("0");
            organ.setTreePath("/" + organ.getOrgId());
            organ.setParentUnit(organ.getOrgId());
            return;
        }
        // 非根节点：父节点不存在时直接抛出异常提醒
        OrganizationEntity parent = organizationRepository.findById(organ.getParentId())
                .orElseThrow(() -> new CommonResourceNotFoundException("父机构不存在"));
        organ.setTreePath(parent.getTreePath() + "/" + organ.getOrgId());
        organ.setParentUnit("0".equals(organ.getOrgType()) ? organ.getOrgId() : parent.getParentUnit());
    }
}
