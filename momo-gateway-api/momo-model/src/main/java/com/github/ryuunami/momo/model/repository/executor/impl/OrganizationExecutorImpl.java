package com.github.ryuunami.momo.model.repository.executor.impl;

import com.github.ryuunami.momo.model.repository.executor.OrganizationExecutor;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 机构 Executor 实现类
 */
@Repository
@RequiredArgsConstructor
public class OrganizationExecutorImpl implements OrganizationExecutor {

    private final JPAQueryFactory jpaQueryFactory;

}
