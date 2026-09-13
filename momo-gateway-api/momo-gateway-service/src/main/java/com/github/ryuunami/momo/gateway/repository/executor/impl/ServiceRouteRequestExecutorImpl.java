package com.github.ryuunami.momo.gateway.repository.executor.impl;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteRequestEntity;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceRouteRequestExecutor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;

public class ServiceRouteRequestExecutorImpl
        extends BaseExecutorImpl<ServiceRouteRequestEntity>
        implements ServiceRouteRequestExecutor {
    public ServiceRouteRequestExecutorImpl(R2dbcEntityTemplate r2dbcEntityTemplate) {
        super(r2dbcEntityTemplate);
    }
}
