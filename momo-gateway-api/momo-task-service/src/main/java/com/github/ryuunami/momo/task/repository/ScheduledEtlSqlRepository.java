package com.github.ryuunami.momo.task.repository;

import com.github.ryuunami.momo.task.entity.ScheduledEtlSql;
import com.github.ryuunami.momo.task.repository.executor.ScheduledEtlSqlExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 数据 ETL 用 SQL Repository
 */
public interface ScheduledEtlSqlRepository
        extends JpaRepository<ScheduledEtlSql, String>,
        ScheduledEtlSqlExecutor {

    /**
     * 根据分组 ID 获取 SQL 转换列表
     *
     * @param groupId 分组ID
     * @return SQL转换列表
     */
    List<ScheduledEtlSql> findByGroupIdOrderByConvertSqlIdAsc(Integer groupId);

    /**
     * 判断指定转换名称是否已存在
     */
    boolean existsByConvertSqlName(String convertSqlName);

    /**
     * 判断除当前 ID 外是否存在相同转换名称
     */
    boolean existsByConvertSqlNameAndConvertSqlIdNot(String convertSqlName, String convertSqlId);

    /**
     * 判断指定数据库是否被作为源库或目标库引用
     */
    boolean existsBySourceDbOrTargetDb(String sourceDb, String targetDb);

}
