package com.github.ryuunami.momo.gateway.repository.executor.impl;

import com.github.ryuunami.momo.gateway.repository.executor.ServiceRouteExecutor;
import com.github.ryuunami.momo.gateway.vo.ServiceRouteVo;
import com.github.ryuunami.momo.gateway.vo.search.ServiceRoutePageSearch;
import com.github.ryuunami.momo.gateway.vo.search.ServiceRouteSearch;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 业务系统服务路由 Executor 实现类
 */
@Repository
@RequiredArgsConstructor
public class ServiceRouteExecutorImpl implements ServiceRouteExecutor {


    @Override
    public PagedModel<ServiceRouteVo> queryServiceRoutePage(ServiceRoutePageSearch search) {
        return null;
    }

    @Override
    public List<ServiceRouteVo> queryServiceRoutes(ServiceRouteSearch search) {
        return null;
    }
}
