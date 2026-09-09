package com.github.ryuunami.momo.gateway.model;

import com.github.ryuunami.momo.gateway.utils.*;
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
public class RouteModel {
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
    private String permissionCurl;
    private String permissionFix;
    private String limiterResolver;
    private Integer limiterReplenishRate;
    private Integer limiterBurstCapacity;
    private Integer limiterRequestedTokens;
    private String limiterClients;
    private List<HeaderModel> headers;
    private List<ParamModel> params;
    private List<PathModel> paths;
    private List<RequestModel> requests;
    private List<ResponseModel> responses;
    private List<FilterModel> filters;
}
