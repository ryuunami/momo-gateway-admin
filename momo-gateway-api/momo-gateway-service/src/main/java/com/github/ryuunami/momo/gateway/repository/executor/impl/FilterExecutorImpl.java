package com.github.ryuunami.momo.gateway.repository.executor.impl;

import com.github.ryuunami.momo.gateway.entity.FilterEntity;
import com.github.ryuunami.momo.gateway.repository.executor.FilterExecutor;
import com.github.ryuunami.momo.gateway.vo.search.FilterPageSearch;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.web.PagedModel;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;

public class FilterExecutorImpl extends BaseExecutorImpl<FilterEntity>
        implements FilterExecutor {

    public FilterExecutorImpl(R2dbcEntityTemplate r2dbcEntityTemplate) {
        super(r2dbcEntityTemplate);
    }

    @Override
    public Mono<PagedModel<FilterEntity>> pagedFilter(FilterPageSearch search) {
        Criteria criteria = Criteria.empty();
        if (StringUtils.hasText(search.getOrgId())) {
            criteria = criteria.and("orgId").is(search.getOrgId());
        }
        if (StringUtils.hasText(search.getFilterType())) {
            criteria = criteria.and("filterType").is(search.getFilterType());
        }
        if (StringUtils.hasText(search.getEnable())) {
            criteria = criteria.and("enable").is(search.getEnable());
        }
        return paged(criteria, search, FilterEntity.class);
    }
}
