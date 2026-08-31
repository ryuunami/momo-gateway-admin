package com.github.ryuunami.momo.gateway.repository.executor.impl;

import com.github.ryuunami.momo.common.utils.PageHelper;
import com.github.ryuunami.momo.common.utils.PageParameter;
import com.github.ryuunami.momo.gateway.repository.executor.BaseExecutor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.relational.core.query.Query;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * <TODO description class purpose>
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/11/13 15:29
 */
@Repository
@RequiredArgsConstructor
public class BaseExecutorImpl<T> implements BaseExecutor<T> {

    private final R2dbcEntityTemplate r2dbcEntityTemplate;

    public <S extends PageParameter> Mono<PagedModel<T>> paged(Criteria criteria, S search, Class<T> clazz) {
        Mono<Long> countMono = r2dbcEntityTemplate.count(Query.query(criteria), clazz);
        Mono<List<T>> listMono = r2dbcEntityTemplate.select(clazz)
                .matching(Query.query(criteria)
                        .limit(search.getSize()).offset(search.getOffset()))
                .all().collectList();
        return Mono.zip(listMono, countMono).flatMap(t2 -> {
            List<T> dataList = t2.getT1();
            Long count = t2.getT2();
            return Mono.just(PageHelper.of(dataList, search.getNumber(), search.getSize(), count));
        });
    }

    public Flux<T> list(Criteria criteria, Class<T> clazz, Sort sort) {
        if(sort != null){
            return r2dbcEntityTemplate.select(clazz).matching(Query.query(criteria).sort(sort)).all();
        }else{
            return r2dbcEntityTemplate.select(clazz).matching(Query.query(criteria)).all();
        }
    }

    public Mono<T> insert(T t) {
        return r2dbcEntityTemplate.insert(t);
    }
}
