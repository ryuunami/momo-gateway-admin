package com.github.ryuunami.momo.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;

/**
 * 角色 VO
 */
@Getter
@Setter
@Schema(description = "角色 VO")
public class RoleVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "角色ID")
    private String roleId;

    @Schema(description = "角色名称")
    private String roleName;

    @Schema(description = "角色代码")
    private String roleCode;

    @Schema(description = "角色描述")
    private String roleNote;

    @Schema(description = "是否公用，公有角色写入token，私有属于当前登录客户端才写入")
    private String isPublic;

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

    @Schema(description = "操作人")
    private String operateUser;
}
