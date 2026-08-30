package com.github.ryuunami.momo.gateway.entity;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;


/**
 * 业务系统服务信息表
 */
@Getter
@Setter
@Table(name = "mo_service")
public class ServiceEntity {

    // 服务ID
    @Id
    @Size(max = 50)
    @Column(value = "service_id")
    private String serviceId;

    // 服务名称
    @Size(max = 100)
    @NotNull
    @Column(value = "service_name")
    private String serviceName;

    // 基础路径
    @Size(max = 100)
    @NotNull
    @Column(value = "base_url")
    private String baseUrl;

    // 权限模式，01远程调用，02固定值，03私钥生产,99或null为不处理
    @Size(max = 2)
    @Column(value = "permission_mode")
    private String permissionMode;

    // 是否启用
    @Size(max = 1)
    @Column(value = "enable")
    private String enable;

    // 创建时间
    @CreatedDate
    @Column(value = "create_time")
    private LocalDateTime createTime;

    // 更新时间
    @LastModifiedDate
    @Column(value = "update_time")
    private LocalDateTime updateTime;

    // 操作人
    @Size(max = 200)
    @Column(value = "operate_user")
    private String operateUser;

}