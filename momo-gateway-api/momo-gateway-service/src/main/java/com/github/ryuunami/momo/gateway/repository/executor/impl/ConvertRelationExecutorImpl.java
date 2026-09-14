package com.github.ryuunami.momo.gateway.repository.executor.impl;

import com.github.ryuunami.momo.gateway.entity.ConvertRelationEntity;
import com.github.ryuunami.momo.gateway.repository.executor.ConvertRelationExecutor;
import com.github.ryuunami.momo.gateway.vo.search.ConvertRelationPageSearch;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.web.PagedModel;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;

public class ConvertRelationExecutorImpl extends BaseExecutorImpl<ConvertRelationEntity>
        implements ConvertRelationExecutor {

    public ConvertRelationExecutorImpl(R2dbcEntityTemplate r2dbcEntityTemplate) {
        super(r2dbcEntityTemplate);
    }

    @Override
    public Mono<PagedModel<ConvertRelationEntity>> pagedConvertRelation(ConvertRelationPageSearch search) {
        Criteria criteria = Criteria.empty();
        if (StringUtils.hasText(search.getConvertType())) {
            criteria = criteria.and("convertType").is(search.getConvertType());
        }
        if (StringUtils.hasText(search.getSourceId())) {
            criteria = criteria.and("sourceId").is(search.getSourceId());
        }
        if (StringUtils.hasText(search.getSourceName())) {
            criteria = criteria.and("sourceName").like("%" + search.getSourceName() + "%");
        }
        if (StringUtils.hasText(search.getTargetId())) {
            criteria = criteria.and("targetId").is(search.getTargetId());
        }
        if (StringUtils.hasText(search.getTargetName())) {
            criteria = criteria.and("targetName").like("%" + search.getTargetName() + "%");
        }
        if (StringUtils.hasText(search.getEnable())) {
            criteria = criteria.and("enable").is(search.getEnable());
        }
        return paged(criteria, search, ConvertRelationEntity.class);
    }
}

