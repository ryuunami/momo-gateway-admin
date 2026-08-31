package com.github.ryuunami.momo.gateway.repository.executor.impl;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteEntity;
import com.github.ryuunami.momo.gateway.repository.executor.BaseExecutor;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceRouteExecutor;
import com.github.ryuunami.momo.gateway.vo.ServiceRouteVo;
import com.github.ryuunami.momo.gateway.vo.search.ServiceRoutePageSearch;
import com.github.ryuunami.momo.gateway.vo.search.ServiceRouteSearch;
import lombok.RequiredArgsConstructor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 业务系统服务路由 Executor 实现类
 */
public class ServiceRouteExecutorImpl
        extends BaseExecutorImpl<ServiceRouteEntity>
        implements ServiceRouteExecutor {

    public ServiceRouteExecutorImpl(R2dbcEntityTemplate r2dbcEntityTemplate) {
        super(r2dbcEntityTemplate);
    }

    @Override
    public Mono<PagedModel<ServiceRouteEntity>> queryServiceRoutePage(ServiceRoutePageSearch search) {
        Criteria criteria = Criteria.empty();
        if (StringUtils.hasText(search.getServiceId())) {
            criteria = criteria.and("serviceId").is(search.getServiceId());
        }
        if (StringUtils.hasText(search.getRouteName())) {
            criteria = criteria.and("routeName").like("%" + search.getRouteName() + "%");
        }
        if (StringUtils.hasText(search.getRequestMethod())) {
            criteria = criteria.and("requestMethod").is(search.getRequestMethod());
        }
        if (StringUtils.hasText(search.getRequestPath())) {
            criteria = criteria.and("requestPath").like(search.getRequestPath() + "%");
        }
        return paged(criteria, search, ServiceRouteEntity.class);
    }

}
