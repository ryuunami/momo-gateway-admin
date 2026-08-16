package com.github.ryuunami.momo.model.repository.executor.impl;

import com.github.ryuunami.momo.model.repository.executor.ServiceExecutor;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 业务系统服务信息 Executor 实现类
 */
@Repository
@RequiredArgsConstructor
public class ServiceExecutorImpl implements ServiceExecutor {

    private final JPAQueryFactory jpaQueryFactory;

}
