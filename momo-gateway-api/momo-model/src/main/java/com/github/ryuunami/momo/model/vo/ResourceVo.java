package com.github.ryuunami.momo.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 业务系统资源 VO
 */
@Getter
@Setter
@Schema(description = "业务系统资源 VO")
public class ResourceVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Size(max = 32, message = "资源ID长度不能超过32个字符")
    @Schema(description = "资源ID")
    private String resourceId;

    @NotBlank(message = "资源名称不能为空")
    @Size(max = 100, message = "资源名称长度不能超过100个字符")
    @Schema(description = "资源名称")
    private String resourceName;

    @NotBlank(message = "资源类型不能为空")
    @Size(max = 20, message = "资源类型长度不能超过20个字符")
    @Schema(description = "资源类型：MENU, BUTTON, API")
    private String resourceType;

    @Size(max = 255, message = "资源地址长度不能超过255个字符")
    @Schema(description = "资源地址、标识")
    private String resourceUri;

    @Size(max = 255, message = "资源描述长度不能超过255个字符")
    @Schema(description = "资源描述")
    private String resourceNote;

    @Size(max = 255, message = "资源图标长度不能超过255个字符")
    @Schema(description = "资源图标")
    private String resourceIcon;

    @Schema(description = "排序号")
    private Integer orderNum;

    @Size(max = 32, message = "父级资源ID长度不能超过32个字符")
    @Schema(description = "父级资源ID")
    private String parentId;

    @NotBlank(message = "客户端ID不能为空")
    @Size(max = 100, message = "客户端ID长度不能超过100个字符")
    @Schema(description = "客户端ID")
    private String clientId;

    @Size(max = 255, message = "是否启用状态长度不能超过255个字符")
    @Schema(description = "是否启用", defaultValue = "1", example = "1")
    @JsonSetter(nulls = Nulls.SKIP)
    private String enable = "1";

    @Schema(description = "创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    @Size(max = 255, message = "操作用户长度不能超过255个字符")
    @Schema(description = "操作用户")
    private String operateUser;
}
