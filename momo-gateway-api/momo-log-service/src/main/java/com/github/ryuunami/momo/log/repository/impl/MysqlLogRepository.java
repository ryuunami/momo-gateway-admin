package com.github.ryuunami.momo.log.repository.impl;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * MySQL 日志持久化实现
 *
 * @author ryuunami
 */
@Repository
@ConditionalOnProperty(prefix = "log", name = "database", havingValue = "mysql")
public class MysqlLogRepository extends AbstractJdbcLogRepository {

    public MysqlLogRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate);
    }
}
