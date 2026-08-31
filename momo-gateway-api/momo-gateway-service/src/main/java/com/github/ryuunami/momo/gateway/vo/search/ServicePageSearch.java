package com.github.ryuunami.momo.gateway.vo.search;

import com.github.ryuunami.momo.common.utils.PageParameter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 业务系统服务信息查询条件
 */
@Getter
@Setter
@Schema(description = "业务系统服务信息分页查询条件")
public class ServicePageSearch extends PageParameter {

    @Schema(description = "服务名称")
    private String serviceName;

    @Schema(title = "基础路径")
    private String baseUrl;


}
