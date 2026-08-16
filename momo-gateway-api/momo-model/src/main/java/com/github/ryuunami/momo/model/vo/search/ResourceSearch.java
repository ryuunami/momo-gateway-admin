package com.github.ryuunami.momo.model.vo.search;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 业务系统资源查询条件
 */
@Getter
@Setter
@Schema(description = "业务系统资源查询条件")
public class ResourceSearch implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "资源名称")
    private String resourceName;

    @Schema(description = "父级资源ID")
    private Integer parentId;

    @Schema(description = "客户端ID")
    private Integer clientId;

}
