package com.github.ryuunami.momo.gateway.repository.executor.impl;

import com.github.ryuunami.momo.gateway.entity.ServiceEntity;
import com.github.ryuunami.momo.gateway.entity.ServiceRouteEntity;
import com.github.ryuunami.momo.gateway.model.RouteModel;
import com.github.ryuunami.momo.gateway.repository.executor.BaseExecutor;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceRouteExecutor;
import com.github.ryuunami.momo.gateway.vo.ServiceRouteVo;
import com.github.ryuunami.momo.gateway.vo.search.ServiceRoutePageSearch;
import com.github.ryuunami.momo.gateway.vo.search.ServiceRouteSearch;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.relational.core.query.Query;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 业务系统服务路由 Executor 实现类
 */
public class ServiceRouteExecutorImpl
        extends BaseExecutorImpl<ServiceRouteEntity>
        implements ServiceRouteExecutor {

    private final R2dbcEntityTemplate r2dbcEntityTemplate;

    public ServiceRouteExecutorImpl(R2dbcEntityTemplate r2dbcEntityTemplate) {
        super(r2dbcEntityTemplate);
        this.r2dbcEntityTemplate = r2dbcEntityTemplate;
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

    @Override
    public Flux<RouteModel> getInterfaces() {
        return r2dbcEntityTemplate.select(ServiceEntity.class)
                .matching(Query.query(Criteria.where("enable").is("1")))
                .all()
                .collectMap(ServiceEntity::getServiceId)
                .flatMapMany(serviceMap -> {
                    if (serviceMap.isEmpty()) {
                        return Flux.empty();
                    }
                    Criteria routeCriteria = Criteria.where("enable").is("1")
                            .and("serviceId").in(serviceMap.keySet());
                    return r2dbcEntityTemplate.select(ServiceRouteEntity.class)
                            .matching(Query.query(routeCriteria).sort(Sort.by(Sort.Direction.ASC, "orderNum")))
                            .all()
                            .map(route -> buildRouteModel(route, serviceMap.get(route.getServiceId())));
                });
    }

    @Override
    public Mono<RouteModel> getInterfaceById(String serviceRouteId) {
        return r2dbcEntityTemplate.select(ServiceRouteEntity.class)
                .matching(Query.query(Criteria.where("serviceRouteId").is(serviceRouteId)))
                .one()
                .flatMap(route -> r2dbcEntityTemplate.select(ServiceEntity.class)
                        .matching(Query.query(Criteria.where("serviceId").is(route.getServiceId())))
                        .one()
                        .map(service -> buildRouteModel(route, service)));
    }

    private RouteModel buildRouteModel(ServiceRouteEntity route, ServiceEntity service) {
        return RouteModel.builder()
                .serviceRouteId(route.getServiceRouteId())
                .serviceId(route.getServiceId())
                .routeName(route.getRouteName())
                .requestMethod(route.getRequestMethod())
                .requestHost(route.getRequestHost())
                .requestPath(route.getRequestPath())
                .requestHeader(route.getRequestHeader())
                .allowUnauthorized(route.getAllowUnauthorized())
                .stripPrefix(route.getStripPrefix())
                .rewriteUrl(route.getRewriteUrl())
                .limiterResolver(route.getLimiterResolver())
                .limiterReplenishRate(route.getLimiterReplenishRate())
                .limiterBurstCapacity(route.getLimiterBurstCapacity())
                .limiterRequestedTokens(route.getLimiterRequestedTokens())
                .limiterClients(route.getLimiterClients())
                .orderNum(route.getOrderNum())
                .baseUrl(service != null ? service.getBaseUrl() : null)
                .permissionMode(service != null ? service.getPermissionMode() : null)
                .build();
    }

}
