package com.github.ryuunami.momo.gateway.repository.executor;

import com.github.ryuunami.momo.gateway.vo.ServiceVo;
import com.github.ryuunami.momo.gateway.vo.search.ServicePageSearch;
import com.github.ryuunami.momo.gateway.vo.search.ServiceSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 业务系统服务信息 Executor 接口类
 */
public interface ServiceExecutor {

    /**
     * 分页查询服务信息
     *
     * @param search 服务分页查询条件
     * @return 服务分页数据
     */
    PagedModel<ServiceVo> queryServicePage(ServicePageSearch search);

    /**
     * 查询服务列表
     *
     * @param search 服务查询条件
     * @return 服务列表
     */
    List<ServiceVo> queryServices(ServiceSearch search);
}
