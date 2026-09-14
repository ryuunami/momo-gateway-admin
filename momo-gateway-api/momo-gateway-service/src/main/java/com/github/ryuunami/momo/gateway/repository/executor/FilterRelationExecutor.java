package com.github.ryuunami.momo.gateway.repository.executor;

import com.github.ryuunami.momo.gateway.entity.FilterRelationEntity;
import com.github.ryuunami.momo.gateway.vo.search.FilterRelationPageSearch;
import org.springframework.data.web.PagedModel;
import reactor.core.publisher.Mono;

public interface FilterRelationExecutor extends BaseExecutor<FilterRelationEntity> {

    Mono<PagedModel<FilterRelationEntity>> pagedFilterRelation(FilterRelationPageSearch search);

}
