package com.github.ryuunami.momo.log.repository.impl;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * PostgreSQL 日志持久化实现
 *
 * @author ryuunami
 */
@Repository
@ConditionalOnProperty(prefix = "log", name = "database", havingValue = "postgresql")
public class PostgresqlLogRepository extends AbstractJdbcLogRepository {

    public PostgresqlLogRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate);
    }
}
