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
 * 请求头增加表
 */
@Getter
@Setter
@Table(name = "gateway_service_route_header")
public class ServiceRouteHeaderEntity {

    // 业务系统请求头ID
    @Id
    @NotNull
    @Size(max = 32)
    @Column(value = "service_route_header_id")
    private String serviceRouteHeaderId;

    // 业务系统接口ID
    @Size(max = 32)
    @Column(value = "service_route_id")
    private String serviceRouteId;

    // 请求头说明
    @Size(max = 100)
    @Column(value = "header_desc")
    private String headerDesc;

    // 请求头键值
    @Size(max = 50)
    @Column(value = "header_key")
    private String headerKey;

    // 请求头值
    @Size(max = 2000)
    @Column(value = "header_value")
    private String headerValue;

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
    @Size(max = 50)
    @Column(value = "operate_user")
    private String operateUser;

}
