package com.github.ryuunami.momo.gateway.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 机构对应类型代码表 VO
 */
@Getter
@Setter
@Schema(description = "机构对应类型代码表 VO")
public class CodeFilterTypeVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "过滤类型代码")
    private String filterTypeCode;

    @Schema(description = "过滤类型名称")
    private String filterTypeName;

    @Schema(description = "是否启用")
    private String enable;

}
