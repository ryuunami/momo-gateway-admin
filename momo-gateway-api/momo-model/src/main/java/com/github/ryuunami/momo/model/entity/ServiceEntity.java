package com.github.ryuunami.momo.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;


/**
 * 业务系统服务信息表
 */
@Getter
@Setter
@Entity
@Table(name = "mo_service")
@EntityListeners(AuditingEntityListener.class)
public class ServiceEntity {

    // 服务ID
    @Id
    @Size(max = 50)
    @Column(name = "service_id", nullable = false, length = 50)
    private String serviceId;

    // 服务名称
    @Size(max = 100)
    @NotNull
    @Column(name = "service_name", nullable = false, length = 100)
    private String serviceName;

    // 基础路径
    @Size(max = 100)
    @NotNull
    @Column(name = "base_url", nullable = false, length = 100)
    private String baseUrl;

    // 权限模式，01远程调用，02固定值，03私钥生产,99或null为不处理
    @Size(max = 2)
    @Column(name = "permission_mode", length = 2)
    private String permissionMode;

    // 是否启用
    @Size(max = 1)
    @Column(name = "enable", length = 1)
    private String enable;

    // 创建时间
    @CreatedDate
    @Column(name = "create_time")
    private LocalDateTime createTime;

    // 更新时间
    @LastModifiedDate
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    // 操作人
    @Size(max = 200)
    @Column(name = "operate_user", length = 200)
    private String operateUser;

}