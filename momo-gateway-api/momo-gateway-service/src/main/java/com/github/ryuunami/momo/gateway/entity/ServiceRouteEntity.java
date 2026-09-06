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
 * 业务系统服务路由表
 */
@Getter
@Setter
@Table(name = "gateway_service_route")
public class ServiceRouteEntity {
    // 服务路由ID
    @Id
    @Size(max = 50)
    @Column(value = "service_route_id")
    private String serviceRouteId;

    // 服务ID
    @Size(max = 50)
    @NotNull
    @Column(value = "service_id")
    private String serviceId;

    // 路由名称
    @Size(max = 100)
    @Column(value = "route_name")
    private String routeName;

    // 路由说明
    @Size(max = 200)
    @Column(value = "route_note")
    private String routeNote;

    // 请求方法
    @Size(max = 50)
    @Column(value = "request_method")
    private String requestMethod;

    // 请求地址
    @Size(max = 100)
    @Column(value = "request_host")
    private String requestHost;

    // 请求路径
    @Size(max = 200)
    @Column(value = "request_path")
    private String requestPath;

    // 请求头
    @Size(max = 100)
    @Column(value = "request_header")
    private String requestHeader;

    // 允许无权限访问
    @Size(max = 1)
    @Column(value = "allow_unauthorized")
    private String allowUnauthorized;

    // 去除前缀
    @Column(value = "strip_prefix")
    private Integer stripPrefix;

    // 重写地址，格式/red/?(?<segment>.*), /${segment}
    @Size(max = 255)
    @Column(value = "rewrite_url")
    private String rewriteUrl;

    // 限流解析器
    @Size(max = 255)
    @Column(value = "limiter_resolver")
    private String limiterResolver;

    // 每秒补充令牌数
    @Column(value = "limiter_replenish_rate")
    private Integer limiterReplenishRate;

    // 令牌桶大小
    @Column(value = "limiter_burst_capacity")
    private Integer limiterBurstCapacity;

    // 每次访问消耗令牌数
    @Column(value = "limiter_requested_tokens")
    private Integer limiterRequestedTokens;

    // 限流客户端，只有针对客户端限流时使用
    @Size(max = 255)
    @Column(value = "limiter_clients")
    private String limiterClients;

    // 序号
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
    @Size(max = 200)
    @Column(value = "operate_user")
    private String operateUser;


}