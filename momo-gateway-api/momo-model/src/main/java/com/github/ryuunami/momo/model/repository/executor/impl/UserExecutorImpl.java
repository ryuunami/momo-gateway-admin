package com.github.ryuunami.momo.model.repository.executor.impl;

import com.github.ryuunami.momo.model.repository.executor.UserExecutor;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 用户 Executor 实现类
 */
@Repository
@RequiredArgsConstructor
public class UserExecutorImpl implements UserExecutor {

    private final JPAQueryFactory jpaQueryFactory;

}
