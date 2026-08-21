package com.github.ryuunami.momo.auth.service;

import com.github.ryuunami.momo.model.vo.ResourceVo;
import com.github.ryuunami.momo.model.vo.TreeListVo;
import com.github.ryuunami.momo.model.vo.search.ResourcePageSearch;
import com.github.ryuunami.momo.model.vo.search.ResourceSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 资源服务接口
 *
 * @author ryuunami
 */
public interface ResourceService {

    /**
     * 根据资源ID获取资源信息
     *
     * @param id 资源ID
     * @return 资源详情 VO
     */
    ResourceVo getResourceById(String id);

    /**
     * 获取资源分页列表
     *
     * @param search 资源分页查询条件
     * @return 资源分页数据模型
     */
    PagedModel<ResourceVo> getResourcePage(ResourcePageSearch search);

    /**
     * 根据条件获取资源列表
     *
     * @param search 资源查询条件
     * @return 资源列表
     */
    List<ResourceVo> getResources(ResourceSearch search);

    /**
     * 新增资源
     *
     * @param resource 待新增的资源信息 VO
     * @return 新增成功后的资源信息 VO
     */
    ResourceVo addResource(ResourceVo resource);

    /**
     * 更新/保存资源信息
     *
     * @param resource 待更新的资源信息 VO
     */
    void saveResource(ResourceVo resource);

    /**
     * 根据资源ID删除资源
     *
     * @param id 待删除的资源ID
     */
    void deleteResource(String id);

    /**
     * 根据客户端ID获取资源树结构
     *
     * @param clientId 客户端ID（可为空）
     * @return 静态树形列表
     */
    List<TreeListVo> getResourceTree(String clientId);

}
