package com.github.ryuunami.momo.gateway.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 过滤关联关系 VO
 */
@Getter
@Setter
@Schema(description = "过滤关联关系 VO")
public class FilterRelationVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "过滤关联ID")
    private String filterRelationId;

    @Schema(description = "过滤ID")
    private String filterId;

    @Schema(description = "关联ID")
    private String relationId;

    @Schema(description = "关联信息描述")
    private String relationDesc;

}
