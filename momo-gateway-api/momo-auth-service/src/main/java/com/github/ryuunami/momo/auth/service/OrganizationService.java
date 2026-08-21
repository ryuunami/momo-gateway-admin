package com.github.ryuunami.momo.auth.service;

import com.github.ryuunami.momo.model.vo.AsyncTreeVo;
import com.github.ryuunami.momo.model.vo.OrganizationVo;
import com.github.ryuunami.momo.model.vo.TreeListVo;
import com.github.ryuunami.momo.model.vo.search.OrganizationPageSearch;
import com.github.ryuunami.momo.model.vo.search.OrganizationSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 组织机构服务接口
 *
 * @author ryuunami
 */
public interface OrganizationService {

    /**
     * 根据机构ID获取机构信息
     *
     * @param id 机构ID
     * @return 机构详情 VO
     */
    OrganizationVo getOrganizationById(String id);

    /**
     * 获取机构分页列表
     *
     * @param search 机构分页查询条件
     * @return 机构分页数据模型
     */
    PagedModel<OrganizationVo> getOrganizationPage(OrganizationPageSearch search);

    /**
     * 根据条件获取机构列表
     *
     * @param search 机构查询条件
     * @return 机构列表
     */
    List<OrganizationVo> getOrganizations(OrganizationSearch search);

    /**
     * 新增机构
     *
     * @param organization 待新增的机构信息 VO
     * @return 新增成功后的机构信息 VO
     */
    OrganizationVo addOrganization(OrganizationVo organization);

    /**
     * 更新/保存机构信息
     *
     * @param organization 待更新的机构信息 VO
     */
    void saveOrganization(OrganizationVo organization);

    /**
     * 根据机构ID删除机构
     *
     * @param id 待删除的机构ID
     */
    void deleteOrganization(String id);

    /**
     * 获取全量机构树结构
     *
     * @return 树形结构机构列表
     */
    List<TreeListVo> getOrganizationTree();

    /**
     * 根据父级ID获取异步机构树（懒加载子节点）
     *
     * @param parentId 父机构ID
     * @return 异步机构树节点列表
     */
    List<AsyncTreeVo> getAsyncOrganizationTree(String parentId);

}
