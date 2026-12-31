package com.github.ryuunami.momo.task.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 数据 ETL 用 SQL 表
 */
@Getter
@Setter
@Entity
@Table(name = "scheduled_etl_sql")
@EntityListeners(AuditingEntityListener.class)
public class ScheduledEtlSql {

    // SQL转换ID
    @Id
    @Size(max = 32)
    @Column(name = "convert_sql_id", nullable = false, length = 32)
    private String convertSqlId;

    // SQL转换名称
    @Size(max = 200)
    @Column(name = "convert_sql_name", length = 200)
    private String convertSqlName;

    // 源数据库
    @Size(max = 50)
    @Column(name = "source_db", length = 50)
    private String sourceDb;

    // 源数据库SQL
    @Lob
    @Column(name = "source_sql")
    private String sourceSql;

    // 目标数据库
    @Size(max = 50)
    @Column(name = "target_db", length = 50)
    private String targetDb;

    // 目标表
    @Size(max = 50)
    @Column(name = "target_table", length = 50)
    private String targetTable;

    // 主键字段，多个逗号分隔
    @Size(max = 200)
    @NotNull
    @Column(name = "key_columns", nullable = false, length = 200)
    private String keyColumns;

    // 写入字段，多个逗号分隔
    @Size(max = 500)
    @Column(name = "target_columns", length = 500)
    private String targetColumns;

    // 写入前执行的SQL
    @Lob
    @Column(name = "pre_sql")
    private String preSql;

    // 写入后执行的SQL
    @Lob
    @Column(name = "post_sql")
    private String postSql;

    // 写入模式: append(附加写入)/overwrite(全覆盖)/upset(更新写入，key冲突不会报错)/delete_upset(删除不存在的，再更新写入)
    @Size(max = 255)
    @Column(name = "write_mode")
    private String writeMode;

    // 分组，大于等于1的整数，用于分组调度
    @Column(name = "group_id")
    private Integer groupId;

    // 创建时间
    @CreatedDate
    @Column(name = "create_time")
    private LocalDateTime createTime;

    // 更新时间
    @LastModifiedDate
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    // 操作人
    @Size(max = 50)
    @Column(name = "operate_user", length = 50)
    private String operateUser;

}