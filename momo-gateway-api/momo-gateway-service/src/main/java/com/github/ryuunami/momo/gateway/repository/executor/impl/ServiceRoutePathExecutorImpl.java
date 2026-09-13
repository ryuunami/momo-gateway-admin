package com.github.ryuunami.momo.gateway.repository.executor.impl;

import com.github.ryuunami.momo.gateway.entity.ServiceRoutePathEntity;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceRoutePathExecutor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;

public class ServiceRoutePathExecutorImpl
        extends BaseExecutorImpl<ServiceRoutePathEntity>
        implements ServiceRoutePathExecutor {
    public ServiceRoutePathExecutorImpl(R2dbcEntityTemplate r2dbcEntityTemplate) {
        super(r2dbcEntityTemplate);
    }
}
