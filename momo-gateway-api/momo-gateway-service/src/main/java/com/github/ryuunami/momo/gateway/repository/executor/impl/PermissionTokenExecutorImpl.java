package com.github.ryuunami.momo.gateway.repository.executor.impl;

import com.github.ryuunami.momo.gateway.entity.PermissionTokenEntity;
import com.github.ryuunami.momo.gateway.repository.executor.PermissionTokenExecutor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;

public class PermissionTokenExecutorImpl extends BaseExecutorImpl<PermissionTokenEntity>
        implements PermissionTokenExecutor {
    public PermissionTokenExecutorImpl(R2dbcEntityTemplate r2dbcEntityTemplate) {
        super(r2dbcEntityTemplate);
    }
}
