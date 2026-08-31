package com.github.ryuunami.momo.gateway.repository.executor;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteEntity;
import com.github.ryuunami.momo.gateway.vo.ServiceRouteVo;
import com.github.ryuunami.momo.gateway.vo.search.ServiceRoutePageSearch;
import com.github.ryuunami.momo.gateway.vo.search.ServiceRouteSearch;
import org.springframework.data.web.PagedModel;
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

}
