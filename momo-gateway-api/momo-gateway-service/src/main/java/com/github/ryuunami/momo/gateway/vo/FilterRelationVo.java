package com.github.ryuunami.momo.gateway.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 过滤用机构对应业务信息 VO
 */
@Getter
@Setter
@Schema(description = "过滤用机构对应业务信息 VO")
public class FilterRelationVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "过滤关联ID")
    private String filterRelationId;

    @Schema(description = "机构ID")
    private String orgId;

    @Schema(description = "过滤类型（code_de_filter_type）")
    private String filterType;

    @Schema(description = "关联ID")
    private String relationId;

    @Schema(description = "关联信息描述")
    private String relationDesc;

    @Schema(description = "是否启用")
    private String enable;

    @Schema(description = "创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    @Schema(description = "操作人")
    private String operateUser;

}
