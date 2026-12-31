package com.github.ryuunami.momo.task.repository;

import com.github.ryuunami.momo.task.entity.ScheduledEtlDb;
import com.github.ryuunami.momo.task.repository.executor.ScheduledEtlDbExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 数据 ETL 用数据库 Repository
 */
public interface ScheduledEtlDbRepository
        extends JpaRepository<ScheduledEtlDb, String>,
        ScheduledEtlDbExecutor {

    /**
     * 判断指定 IP、端口、库名的数据库是否已存在
     */
    boolean existsByDbIpAndDbPortAndDbName(String dbIp, Integer dbPort, String dbName);

    /**
     * 判断除当前 ID 外是否存在相同 IP、端口、库名的数据库
     */
    boolean existsByDbIpAndDbPortAndDbNameAndConvertDbIdNot(
            String dbIp,
            Integer dbPort,
            String dbName,
            String convertDbId
    );

}
