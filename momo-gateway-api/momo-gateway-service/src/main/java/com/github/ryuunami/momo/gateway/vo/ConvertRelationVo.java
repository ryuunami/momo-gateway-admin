package com.github.ryuunami.momo.gateway.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * ID关联 VO
 */
@Getter
@Setter
@Schema(description = "ID关联 VO")
public class ConvertRelationVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "转换关联ID")
    private String convertRelationId;

    @Schema(description = "原ID")
    private String sourceId;

    @Schema(description = "原名称")
    private String sourceName;

    @Schema(description = "目标ID")
    private String targetId;

    @Schema(description = "目标名称")
    private String targetName;

    @Schema(description = "转换类型")
    private String convertType;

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
