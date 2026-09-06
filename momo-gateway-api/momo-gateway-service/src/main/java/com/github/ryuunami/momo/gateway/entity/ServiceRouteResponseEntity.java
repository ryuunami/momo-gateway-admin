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
 * 响应信息转换表
 */
@Getter
@Setter
@Table(name = "gateway_service_route_response")
public class ServiceRouteResponseEntity {

    // 响应体转换ID
    @Id
    @NotNull
    @Size(max = 32)
    @Column(value = "service_route_response_id")
    private String serviceRouteResponseId;

    // 业务系统接口ID
    @Size(max = 32)
    @Column(value = "service_route_id")
    private String serviceRouteId;

    // 转换路径
    @Size(max = 500)
    @Column(value = "convert_path")
    private String convertPath;

    // 转换类型
    @Size(max = 50)
    @Column(value = "convert_type")
    private String convertType;

    // 无关联处理方式
    @Size(max = 10)
    @Column(value = "process_method_code")
    private String processMethodCode;

    // 无关联处理固定值
    @Size(max = 100)
    @Column(value = "process_method_fixed_value")
    private String processMethodFixedValue;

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
