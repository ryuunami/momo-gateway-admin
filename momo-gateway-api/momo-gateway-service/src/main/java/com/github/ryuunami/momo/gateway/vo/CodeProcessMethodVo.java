package com.github.ryuunami.momo.gateway.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 代码表-无关联处理方式 VO
 */
@Getter
@Setter
@Schema(description = "代码表-无关联处理方式 VO")
public class CodeProcessMethodVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "处理方法代码")
    private String processMethodCode;

    @Schema(description = "处理方法名称")
    private String processMethodName;

    @Schema(description = "是否启用")
    private String enable;

}
