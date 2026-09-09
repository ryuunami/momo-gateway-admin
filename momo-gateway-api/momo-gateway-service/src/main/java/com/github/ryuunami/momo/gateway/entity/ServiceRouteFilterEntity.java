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
 * 业务系统接口数据过滤表
 */
@Getter
@Setter
@Table(name = "gateway_service_route_filter")
public class ServiceRouteFilterEntity {

    // 业务系统数据过滤ID
    @Id
    @NotNull
    @Size(max = 32)
    @Column(value = "service_route_filter_id")
    private String serviceRouteFilterId;

    // 业务系统接口ID
    @Size(max = 32)
    @Column(value = "service_route_id")
    private String serviceRouteId;

    // 请求头
    @Size(max = 100)
    @Column(value = "filter_header")
    private String filterHeader;

    // 过滤位置
    @Size(max = 100)
    @Column(value = "filter_position")
    private String filterPosition;

    // 过滤类型
    @Size(max = 50)
    @Column(value = "filter_type")
    private String filterType;

    // 过滤路径
    @Size(max = 2000)
    @Column(value = "filter_path")
    private String filterPath;

    // 序号
    @Size(max = 2000)
    @Column(value = "order_num")
    private Integer orderNum;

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
