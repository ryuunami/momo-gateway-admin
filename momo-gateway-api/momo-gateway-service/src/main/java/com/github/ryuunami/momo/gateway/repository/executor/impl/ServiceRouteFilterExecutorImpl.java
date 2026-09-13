package com.github.ryuunami.momo.gateway.repository.executor.impl;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteFilterEntity;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceRouteFilterExecutor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;

public class ServiceRouteFilterExecutorImpl
        extends BaseExecutorImpl<ServiceRouteFilterEntity>
        implements ServiceRouteFilterExecutor {

    public ServiceRouteFilterExecutorImpl(R2dbcEntityTemplate r2dbcEntityTemplate) {
        super(r2dbcEntityTemplate);
    }
}
