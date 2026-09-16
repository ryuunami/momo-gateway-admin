package com.github.ryuunami.momo.gateway.repository.executor;

import com.github.ryuunami.momo.gateway.entity.FilterEntity;
import com.github.ryuunami.momo.gateway.vo.search.FilterPageSearch;
import org.springframework.data.web.PagedModel;
import reactor.core.publisher.Mono;

public interface FilterExecutor extends BaseExecutor<FilterEntity> {

    Mono<PagedModel<FilterEntity>> pagedFilter(FilterPageSearch search);

}
