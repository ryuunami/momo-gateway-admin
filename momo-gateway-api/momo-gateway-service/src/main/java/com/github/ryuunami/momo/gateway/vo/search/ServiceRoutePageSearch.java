package com.github.ryuunami.momo.gateway.vo.search;

import com.github.ryuunami.momo.common.utils.PageParameter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 业务系统服务路由查询条件
 */
@Getter
@Setter
@Schema(description = "业务系统服务路由查询条件")
public class ServiceRoutePageSearch extends PageParameter {

    @Schema(description = "服务ID")
    private String serviceId;

    @Schema(description = "路由名称")
    private String routeName;

    @Schema(description = "请求方法")
    private String requestMethod;

    @Schema(description = "请求路径")
    private String requestPath;
}
