package com.github.ryuunami.momo.gateway.repository.executor.impl;

import com.github.ryuunami.momo.gateway.entity.ServiceEntity;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceExecutor;
import com.github.ryuunami.momo.gateway.vo.ServiceVo;
import com.github.ryuunami.momo.gateway.vo.search.ServicePageSearch;
import com.github.ryuunami.momo.gateway.vo.search.ServiceSearch;
import lombok.RequiredArgsConstructor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 业务系统服务信息 Executor 实现类
 */
public class ServiceExecutorImpl
        extends BaseExecutorImpl<ServiceEntity>
        implements ServiceExecutor {

    public ServiceExecutorImpl(R2dbcEntityTemplate r2dbcEntityTemplate) {
        super(r2dbcEntityTemplate);
    }

    @Override
    public Mono<PagedModel<ServiceEntity>> queryServicePage(ServicePageSearch search) {
        Criteria criteria = Criteria.empty();
        if (StringUtils.hasText(search.getServiceName())) {
            criteria = criteria.and("serviceName").like("%" + search.getServiceName() + "%");
        }
        if (StringUtils.hasText(search.getBaseUrl())) {
            criteria = criteria.and("baseUrl").like(search.getBaseUrl() + "%");
        }
        return paged(criteria, search, ServiceEntity.class);
    }

    @Override
    public Flux<ServiceEntity> queryServices(String enable) {
        Criteria criteria = Criteria.empty();
        if (StringUtils.hasText(enable)) {
            criteria = criteria.and("enable").is(enable);
        }
        return list(criteria, ServiceEntity.class, null);
    }
}
