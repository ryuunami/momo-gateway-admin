package com.github.ryuunami.momo.gateway.repository.executor.impl;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteParamEntity;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceRouteParamExecutor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;

public class ServiceRouteParamExecutorImpl
        extends BaseExecutorImpl<ServiceRouteParamEntity>
        implements ServiceRouteParamExecutor {
    public ServiceRouteParamExecutorImpl(R2dbcEntityTemplate r2dbcEntityTemplate) {
        super(r2dbcEntityTemplate);
    }
}
