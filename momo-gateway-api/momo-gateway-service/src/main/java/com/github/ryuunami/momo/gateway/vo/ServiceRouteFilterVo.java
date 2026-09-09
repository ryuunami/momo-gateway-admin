package com.github.ryuunami.momo.gateway.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 业务系统接口数据过滤 VO
 */
@Getter
@Setter
@Schema(description = "业务系统接口数据过滤 VO")
public class ServiceRouteFilterVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "业务系统数据过滤ID")
    private String serviceRouteFilterId;

    @Schema(description = "业务系统接口ID")
    private String serviceRouteId;

    @Schema(description = "请求头")
    private String filterHeader;

    @Schema(description = "过滤位置")
    private String filterPosition;

    @Schema(description = "过滤类型")
    private String filterType;

    @Schema(description = "过滤路径")
    private String filterPath;

    @Schema(description = "序号")
    private Integer orderNum;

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
