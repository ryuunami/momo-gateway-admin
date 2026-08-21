package com.github.ryuunami.momo.model.repository.executor;

import com.github.ryuunami.momo.model.vo.ClientManageVo;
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
}
