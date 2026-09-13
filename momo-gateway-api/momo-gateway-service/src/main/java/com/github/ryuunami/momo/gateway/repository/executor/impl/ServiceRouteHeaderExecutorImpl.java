package com.github.ryuunami.momo.gateway.repository.executor.impl;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteHeaderEntity;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceRouteHeaderExecutor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;

public class ServiceRouteHeaderExecutorImpl
        extends BaseExecutorImpl<ServiceRouteHeaderEntity>
        implements ServiceRouteHeaderExecutor {
    public ServiceRouteHeaderExecutorImpl(R2dbcEntityTemplate r2dbcEntityTemplate) {
        super(r2dbcEntityTemplate);
    }
}
