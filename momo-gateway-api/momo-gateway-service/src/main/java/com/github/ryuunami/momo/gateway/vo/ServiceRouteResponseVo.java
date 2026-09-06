package com.github.ryuunami.momo.gateway.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 响应信息转换 VO
 */
@Getter
@Setter
@Schema(description = "响应信息转换 VO")
public class ServiceRouteResponseVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "响应体转换ID")
    private String serviceRouteResponseId;

    @Schema(description = "业务系统接口ID")
    private String serviceRouteId;

    @Schema(description = "转换路径")
    private String convertPath;

    @Schema(description = "转换类型")
    private String convertType;

    @Schema(description = "无关联处理方式")
    private String processMethodCode;

    @Schema(description = "无关联处理固定值")
    private String processMethodFixedValue;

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
