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
 * 业务系统服务路由表
 */
@Getter
@Setter
@Entity
@Table(name = "mo_service_route")
@EntityListeners(AuditingEntityListener.class)
public class ServiceRouteEntity {
    // 服务路由ID
    @Id
    @Size(max = 50)
    @Column(name = "service_route_id", nullable = false, length = 50)
    private String serviceRouteId;

    // 服务ID
    @Size(max = 50)
    @NotNull
    @Column(name = "service_id", nullable = false, length = 50)
    private String serviceId;

    // 路由名称
    @Size(max = 100)
    @Column(name = "route_name", length = 100)
    private String routeName;

    // 路由说明
    @Size(max = 200)
    @Column(name = "route_note", length = 200)
    private String routeNote;

    // 请求方法
    @Size(max = 50)
    @Column(name = "request_method", length = 50)
    private String requestMethod;

    // 请求地址
    @Size(max = 100)
    @Column(name = "request_host", length = 100)
    private String requestHost;

    // 请求路径
    @Size(max = 200)
    @Column(name = "request_path", length = 200)
    private String requestPath;

    // 请求头
    @Size(max = 100)
    @Column(name = "request_header", length = 100)
    private String requestHeader;

    // 允许无权限访问
    @Size(max = 1)
    @Column(name = "allow_unauthorized", length = 1)
    private String allowUnauthorized;

    // 去除前缀
    @Column(name = "strip_prefix")
    private Integer stripPrefix;

    // 重写地址，格式/red/?(?<segment>.*), /${segment}
    @Size(max = 255)
    @Column(name = "rewrite_url")
    private String rewriteUrl;

    // 限流解析器
    @Size(max = 255)
    @Column(name = "limiter_resolver")
    private String limiterResolver;

    // 每秒补充令牌数
    @Column(name = "limiter_replenish_rate")
    private Integer limiterReplenishRate;

    // 令牌桶大小
    @Column(name = "limiter_burst_capacity")
    private Integer limiterBurstCapacity;

    // 每次访问消耗令牌数
    @Column(name = "limiter_requested_tokens")
    private Integer limiterRequestedTokens;

    // 限流客户端，只有针对客户端限流时使用
    @Size(max = 255)
    @Column(name = "limiter_clients")
    private String limiterClients;

    // 序号
    @Column(name = "order_num")
    private Integer orderNum;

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