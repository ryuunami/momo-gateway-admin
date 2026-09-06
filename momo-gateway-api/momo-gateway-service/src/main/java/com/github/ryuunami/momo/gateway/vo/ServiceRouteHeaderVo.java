package com.github.ryuunami.momo.gateway.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 请求头增加 VO
 */
@Getter
@Setter
@Schema(description = "请求头增加 VO")
public class ServiceRouteHeaderVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "业务系统请求头ID")
    private String serviceRouteHeaderId;

    @Schema(description = "业务系统接口ID")
    private String serviceRouteId;

    @Schema(description = "请求头说明")
    private String headerDesc;

    @Schema(description = "请求头键值")
    private String headerKey;

    @Schema(description = "请求头值")
    private String headerValue;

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
