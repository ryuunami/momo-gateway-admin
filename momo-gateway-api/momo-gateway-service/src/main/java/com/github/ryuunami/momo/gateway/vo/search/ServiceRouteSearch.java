package com.github.ryuunami.momo.gateway.vo.search;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 业务系统服务路由查询条件
 */
@Getter
@Setter
@Schema(description = "业务系统服务路由查询条件")
public class ServiceRouteSearch implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "服务ID")
    private String serviceId;

    @Schema(description = "路由名称")
    private String routeName;

}
