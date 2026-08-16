package com.github.ryuunami.momo.model.repository.executor.impl;

import com.github.ryuunami.momo.model.repository.executor.ClientManageExecutor;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 客户端管理 Executor 实现类
 */
@Repository
@RequiredArgsConstructor
public class ClientManageExecutorImpl implements ClientManageExecutor {

    private final JPAQueryFactory jpaQueryFactory;

}
