package com.github.ryuunami.momo.gateway.vo.search;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

/**
 * 业务系统服务信息查询条件
 */
@Getter
@Setter
@Schema(description = "业务系统服务信息查询条件")
public class ServiceSearch implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "服务名称")
    private String serviceName;

}
