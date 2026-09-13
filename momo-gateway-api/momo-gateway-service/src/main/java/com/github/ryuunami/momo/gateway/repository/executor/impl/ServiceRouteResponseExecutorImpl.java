package com.github.ryuunami.momo.gateway.repository.executor.impl;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteResponseEntity;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceRouteResponseExecutor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;

public class ServiceRouteResponseExecutorImpl
        extends BaseExecutorImpl<ServiceRouteResponseEntity>
        implements ServiceRouteResponseExecutor {
    public ServiceRouteResponseExecutorImpl(R2dbcEntityTemplate r2dbcEntityTemplate) {
        super(r2dbcEntityTemplate);
    }
}
