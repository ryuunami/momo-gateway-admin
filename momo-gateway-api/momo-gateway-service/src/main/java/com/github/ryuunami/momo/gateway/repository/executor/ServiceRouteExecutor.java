package com.github.ryuunami.momo.gateway.repository.executor;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteEntity;
import com.github.ryuunami.momo.gateway.model.RouteModel;
import com.github.ryuunami.momo.gateway.vo.ServiceRouteVo;
import com.github.ryuunami.momo.gateway.vo.search.ServiceRoutePageSearch;
import com.github.ryuunami.momo.gateway.vo.search.ServiceRouteSearch;
import org.springframework.data.web.PagedModel;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 业务系统服务路由 Executor 接口类
 */
public interface ServiceRouteExecutor extends BaseExecutor<ServiceRouteEntity> {

    /**
     * 分页查询服务路由信息
     *
     * @param search 服务路由分页查询条件
     * @return 服务路由分页数据
     */
    Mono<PagedModel<ServiceRouteEntity>> queryServiceRoutePage(ServiceRoutePageSearch search);

    /**
     * 获取所有启用的路由接口信息
     *
     * @return 路由接口列表
     */
    Flux<RouteModel> getInterfaces();

    /**
     * 根据服务路由ID获取路由接口信息
     *
     * @param serviceRouteId 服务路由ID
     * @return 路由接口信息
     */
    Mono<RouteModel> getInterfaceById(String serviceRouteId);

}
