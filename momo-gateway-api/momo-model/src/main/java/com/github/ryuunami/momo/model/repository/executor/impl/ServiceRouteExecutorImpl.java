package com.github.ryuunami.momo.model.repository.executor.impl;

import com.github.ryuunami.momo.model.repository.executor.ServiceRouteExecutor;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 业务系统服务路由 Executor 实现类
 */
@Repository
@RequiredArgsConstructor
public class ServiceRouteExecutorImpl implements ServiceRouteExecutor {

    private final JPAQueryFactory jpaQueryFactory;

}
