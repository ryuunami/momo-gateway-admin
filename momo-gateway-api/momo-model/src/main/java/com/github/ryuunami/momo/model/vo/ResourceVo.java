package com.github.ryuunami.momo.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;

/**
 * 业务系统资源 VO
 */
@Getter
@Setter
@Schema(description = "业务系统资源 VO")
public class ResourceVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "资源ID")
    private String resourceId;

    @Schema(description = "资源名称")
    private String resourceName;

    @Schema(description = "资源类型：MENU, BUTTON, API")
    private String resourceType;

    @Schema(description = "资源地址、标识")
    private String resourceUri;

    @Schema(description = "资源描述")
    private String resourceNote;

    @Schema(description = "资源图标")
    private String resourceIcon;

    @Schema(description = "排序号")
    private Integer orderNum;

    @Schema(description = "父级资源ID")
    private String parentId;

    @Schema(description = "客户端ID")
    private String clientId;

    @Schema(description = "是否启用")
    private String enable;

    @Schema(description = "创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Instant createTime;

    @Schema(description = "更新时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Instant updateTime;

    @Schema(description = "操作用户")
    private String operateUser;
}
