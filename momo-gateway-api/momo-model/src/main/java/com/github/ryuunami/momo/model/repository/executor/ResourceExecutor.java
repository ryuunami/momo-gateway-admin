package com.github.ryuunami.momo.model.repository.executor;

import com.github.ryuunami.momo.model.entity.ResourceEntity;
import com.github.ryuunami.momo.model.vo.ResourceVo;
import com.github.ryuunami.momo.model.vo.search.ResourcePageSearch;
import com.github.ryuunami.momo.model.vo.search.ResourceSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 业务系统资源 Executor 接口类
 */
public interface ResourceExecutor {

    /**
     * 分页查询资源信息
     *
     * @param search 资源分页查询条件
     * @return 资源分页数据
     */
    PagedModel<ResourceVo> queryResourcePage(ResourcePageSearch search);

    /**
     * 查询资源列表
     *
     * @param search 资源查询条件
     * @return 资源列表
     */
    List<ResourceVo> queryResources(ResourceSearch search);

    /**
     * 通过角色取得资源
     *
     * @param roleIds 角色ID列表
     * @param clientId 客户端ID
     * @return 资源实体列表
     */
    List<ResourceEntity> getResourcesByRoleIds(List<String> roleIds, String clientId);

    /**
     * 根据客户端ID查询资源树形列表
     *
     * @param clientId 客户端ID
     * @return 静态树形列表
     */
    List<com.github.ryuunami.momo.model.vo.TreeListVo> queryResourceTree(String clientId);

}
