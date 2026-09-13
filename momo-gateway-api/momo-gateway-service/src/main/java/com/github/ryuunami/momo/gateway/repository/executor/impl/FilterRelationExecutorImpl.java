package com.github.ryuunami.momo.gateway.repository.executor.impl;

import com.github.ryuunami.momo.gateway.entity.FilterRelationEntity;
import com.github.ryuunami.momo.gateway.repository.executor.FilterRelationExecutor;
import com.github.ryuunami.momo.gateway.vo.search.FilterRelationPageSearch;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.web.PagedModel;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;

public class FilterRelationExecutorImpl extends BaseExecutorImpl<FilterRelationEntity>
        implements FilterRelationExecutor {

    public FilterRelationExecutorImpl(R2dbcEntityTemplate r2dbcEntityTemplate) {
        super(r2dbcEntityTemplate);
    }

    @Override
    public Mono<PagedModel<FilterRelationEntity>> pagedFilterRelation(FilterRelationPageSearch search) {
        Criteria criteria = Criteria.empty();
        if (StringUtils.hasText(search.getOrgId())) {
            criteria = criteria.and("orgId").is(search.getOrgId());
        }
        if (StringUtils.hasText(search.getFilterType())) {
            criteria = criteria.and("filterType").is(search.getFilterType());
        }
        if (StringUtils.hasText(search.getRelationId())) {
            criteria = criteria.and("relationId").is(search.getRelationId());
        }
        if (StringUtils.hasText(search.getRelationDesc())) {
            criteria = criteria.and("relationDesc").like("%" + search.getRelationDesc() + "%");
        }
        return paged(criteria, search, FilterRelationEntity.class);
    }
}
