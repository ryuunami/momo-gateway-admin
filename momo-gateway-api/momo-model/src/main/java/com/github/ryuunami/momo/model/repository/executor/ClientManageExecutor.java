package com.github.ryuunami.momo.model.repository.executor;

import com.github.ryuunami.momo.model.vo.ClientManageVo;
import com.github.ryuunami.momo.model.vo.ClientTidyVo;
import com.github.ryuunami.momo.model.vo.search.ClientManagePageSearch;
import com.github.ryuunami.momo.model.vo.search.ClientManageSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 客户端管理 Executor 接口类
 */
public interface ClientManageExecutor {

    /**
     * 分页查询客户端管理信息
     *
     * @param search 客户端管理分页查询条件
     * @return 客户端管理分页数据
     */
    PagedModel<ClientManageVo> queryClientManagePage(ClientManagePageSearch search);

    /**
     * 查询客户端管理列表
     *
     * @param search 客户端管理查询条件
     * @return 客户端管理列表
     */
    List<ClientManageVo> queryClientManages(ClientManageSearch search);

    /**
     * 查询客户端管理列表
     *
     * @return 客户端管理列表
     */
    List<ClientTidyVo> queryClientForChoose();

    /**
     * 批量查询已发布到 oauth2_registered_client 的客户端ID集合
     *
     * @param clientIds 客户端ID集合
     * @return 已发布的客户端ID集合
     */
    java.util.Set<String> findPublishedClientIds(java.util.Collection<String> clientIds);

    /**
     * 从 oauth2_registered_client 表中删除指定客户端注册信息
     *
     * @param clientId 客户端业务ID
     * @param id       客户端主键ID
     * @return 影响行数
     */
    int deleteRegisteredClient(String clientId, String id);
}
