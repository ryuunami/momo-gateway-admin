package com.github.ryuunami.momo.gateway.repository.executor.impl;

import com.github.ryuunami.momo.gateway.entity.FilterRelationEntity;
import com.github.ryuunami.momo.gateway.repository.executor.FilterRelationExecutor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;

public class FilterRelationExecutorImpl
        extends BaseExecutorImpl<FilterRelationEntity>
        implements FilterRelationExecutor {

    public FilterRelationExecutorImpl(R2dbcEntityTemplate r2dbcEntityTemplate) {
        super(r2dbcEntityTemplate);
    }
}
