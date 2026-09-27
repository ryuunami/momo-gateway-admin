package com.github.ryuunami.momo.log.repository.impl;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * ClickHouse 日志持久化实现
 *
 * @author ryuunami
 */
@Repository
@ConditionalOnProperty(prefix = "log", name = "database", havingValue = "clickhouse", matchIfMissing = true)
public class ClickhouseLogRepository extends AbstractJdbcLogRepository {

    public ClickhouseLogRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate);
    }
}
