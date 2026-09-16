package com.github.ryuunami.momo.gateway.repository.executor;

import com.github.ryuunami.momo.gateway.entity.ConvertRelationEntity;
import com.github.ryuunami.momo.gateway.vo.search.ConvertRelationPageSearch;
import org.springframework.data.web.PagedModel;
import reactor.core.publisher.Mono;

public interface ConvertRelationExecutor extends BaseExecutor<ConvertRelationEntity> {

    Mono<PagedModel<ConvertRelationEntity>> pagedConvertRelation(ConvertRelationPageSearch search);

}
