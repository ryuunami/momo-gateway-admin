package com.github.ryuunami.momo.task.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 数据 ETL 用数据库表
 */
@Getter
@Setter
@Entity
@Table(name = "scheduled_etl_db")
@EntityListeners(AuditingEntityListener.class)
public class ScheduledEtlDb {

    // 数据库ID
    @Id
    @Size(max = 32)
    @Column(name = "convert_db_id", nullable = false, length = 32)
    private String convertDbId;

    // 数据库描述
    @Size(max = 200)
    @Column(name = "db_describe", length = 200)
    private String dbDescribe;

    // 数据库类型
    @Size(max = 50)
    @Column(name = "db_type", length = 50)
    private String dbType;

    // 数据库IP地址
    @Size(max = 500)
    @Column(name = "db_ip", length = 500)
    private String dbIp;

    // 数据库端口
    @Column(name = "db_port")
    private Integer dbPort;

    // 数据库名称
    @Size(max = 50)
    @Column(name = "db_name", length = 50)
    private String dbName;

    // 数据库驱动
    @Size(max = 100)
    @Column(name = "db_driver", length = 100)
    private String dbDriver;

    // 数据库连接串
    @Size(max = 500)
    @Column(name = "db_url", length = 500)
    private String dbUrl;

    // 数据库登录名
    @Size(max = 50)
    @Column(name = "db_user", length = 50)
    private String dbUser;

    // 数据库密码
    @Size(max = 50)
    @Column(name = "db_password", length = 50)
    private String dbPassword;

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