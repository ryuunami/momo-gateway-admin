package com.github.ryuunami.momo.gateway.repository.executor;

import com.github.ryuunami.momo.common.utils.PageParameter;
import org.springframework.data.domain.Sort;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.web.PagedModel;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * <TODO description class purpose>
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/11/13 15:13
 */

public interface BaseExecutor<T> {

    <S extends PageParameter> Mono<PagedModel<T>> paged(Criteria criteria, S search, Class<T> clazz);
    Flux<T> list(Criteria criteria, Class<T> clazz, Sort sort);

    Mono<T> insert(T t);

}
