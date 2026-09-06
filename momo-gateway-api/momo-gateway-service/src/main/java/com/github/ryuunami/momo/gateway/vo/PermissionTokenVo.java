package com.github.ryuunami.momo.gateway.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 业务系统令牌信息 VO
 */
@Getter
@Setter
@Schema(description = "业务系统令牌信息 VO")
public class PermissionTokenVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "业务系统令牌信息ID")
    private String permissionTokenId;

    @Schema(description = "业务系统ID")
    private String serviceId;

    @Schema(description = "用户ID(为空沿用原令牌信息)")
    private String userId;

    @Schema(description = "登录ID(为空沿用原令牌信息)")
    private String loginId;

    @Schema(description = "用户姓名(为空沿用原令牌信息)")
    private String userName;

    @Schema(description = "机构ID(为空沿用原令牌信息)")
    private String orgId;

    @Schema(description = "机构代码(为空沿用原令牌信息)")
    private String orgCode;

    @Schema(description = "机构名称(为空沿用原令牌信息)")
    private String orgName;

    @Schema(description = "角色(多个逗号分割，为空沿用原令牌信息)")
    private String roles;

    @Schema(description = "客户端ID(为空沿用原令牌信息)")
    private String clientId;

    @Schema(description = "访问范围(多个逗号分割，为空沿用原令牌信息)")
    private String scope;

    @Schema(description = "token有效期，大于10分钟")
    private Integer tokenLiveMinute;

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
