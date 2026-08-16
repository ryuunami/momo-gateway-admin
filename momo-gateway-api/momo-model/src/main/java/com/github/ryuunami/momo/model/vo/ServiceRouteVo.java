package com.github.ryuunami.momo.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;

/**
 * 业务系统服务路由 VO
 */
@Getter
@Setter
@Schema(description = "业务系统服务路由 VO")
public class ServiceRouteVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "服务路由ID")
    private String serviceRouteId;

    @Schema(description = "服务ID")
    private String serviceId;

    @Schema(description = "路由名称")
    private String routeName;

    @Schema(description = "路由说明")
    private String routeNote;

    @Schema(description = "请求方法")
    private String requestMethod;

    @Schema(description = "请求地址")
    private String requestHost;

    @Schema(description = "请求路径")
    private String requestPath;

    @Schema(description = "请求头")
    private String requestHeader;

    @Schema(description = "允许无权限访问")
    private String allowUnauthorized;

    @Schema(description = "去除前缀")
    private Integer stripPrefix;

    @Schema(description = "重写地址，格式/red/?(?<segment>.*), /${segment}")
    private String rewriteUrl;

    @Schema(description = "限流解析器")
    private String limiterResolver;

    @Schema(description = "每秒补充令牌数")
    private Integer limiterReplenishRate;

    @Schema(description = "令牌桶大小")
    private Integer limiterBurstCapacity;

    @Schema(description = "每次访问消耗令牌数")
    private Integer limiterRequestedTokens;

    @Schema(description = "限流客户端，只有针对客户端限流时使用")
    private String limiterClients;

    @Schema(description = "序号")
    private Integer orderNum;

    @Schema(description = "是否启用")
    private String enable;

    @Schema(description = "创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Instant createTime;

    @Schema(description = "更新时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Instant updateTime;

    @Schema(description = "操作人")
    private String operateUser;
}
