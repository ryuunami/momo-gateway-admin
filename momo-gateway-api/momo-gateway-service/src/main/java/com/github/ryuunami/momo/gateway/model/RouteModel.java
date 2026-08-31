package com.github.ryuunami.momo.gateway.model;

import lombok.*;

import java.util.List;

/**
 * <TODO description class purpose>
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/10/16 14:33
 */
@Data
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceModel {
    private String serviceRouteId;
    private String serviceId;
    private String routeName;
    private String requestMethod;
    private String requestHost;
    private String requestPath;
    private String requestHeader;
    private String allowUnauthorized;
    private Integer stripPrefix;
    private String rewriteUrl;
    private Integer orderNum;
    private String baseUrl;
    private String permissionMode;
    private String limiterResolver;
    private Integer limiterReplenishRate;
    private Integer limiterBurstCapacity;
    private Integer limiterRequestedTokens;
    private String limiterClients;
}
