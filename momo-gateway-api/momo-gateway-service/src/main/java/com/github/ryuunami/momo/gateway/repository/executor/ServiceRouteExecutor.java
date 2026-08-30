package com.github.ryuunami.momo.gateway.repository.executor;

import com.github.ryuunami.momo.gateway.vo.ServiceRouteVo;
import com.github.ryuunami.momo.gateway.vo.search.ServiceRoutePageSearch;
import com.github.ryuunami.momo.gateway.vo.search.ServiceRouteSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 业务系统服务路由 Executor 接口类
 */
public interface ServiceRouteExecutor {

    /**
     * 分页查询服务路由信息
     *
     * @param search 服务路由分页查询条件
     * @return 服务路由分页数据
     */
    PagedModel<ServiceRouteVo> queryServiceRoutePage(ServiceRoutePageSearch search);

    /**
     * 查询服务路由列表
     *
     * @param search 服务路由查询条件
     * @return 服务路由列表
     */
    List<ServiceRouteVo> queryServiceRoutes(ServiceRouteSearch search);
}
