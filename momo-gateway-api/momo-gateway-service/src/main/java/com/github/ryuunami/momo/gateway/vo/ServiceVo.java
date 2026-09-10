package com.github.ryuunami.momo.gateway.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 业务系统服务信息 VO
 */
@Getter
@Setter
@Schema(description = "业务系统服务信息 VO")
public class ServiceVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "服务ID")
    private String serviceId;

    @Schema(description = "服务名称")
    private String serviceName;

    @Schema(description = "基础路径")
    private String baseUrl;

    @Schema(description = "权限模式，01远程调用（curl），02固定值，03私钥生产(oauth模块私钥),99或null为不处理")
    private String permissionMode;

    @Schema(description = "权限远程调用（curl）")
    private String permissionCurl;

    @Schema(description = "权限固定值，header中，key,value形式")
    private String permissionFix;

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

    @Schema(title = "业务服务令牌配置")
    private PermissionTokenVo permissionTokenVo;
}
