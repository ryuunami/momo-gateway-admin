package com.github.ryuunami.momo.gateway.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 转换类型码表 VO
 */
@Getter
@Setter
@Schema(description = "转换类型码表 VO")
public class CodeConvertTypeVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "转换类型代码")
    private String convertTypeCode;

    @Schema(description = "转换类型名称")
    private String convertTypeName;

    @Schema(description = "是否启用")
    private String enable;

}
