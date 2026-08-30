package com.github.ryuunami.momo.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 客户端管理 VO
 */
@Getter
@Setter
@Schema(description = "客户端管理 VO")
public class ClientManageVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "客户端管理ID")
    private String clientManageId;

    @NotBlank(message = "客户端ID不能为空")
    @Size(max = 100, message = "客户端ID长度不能超过100个字符")
    @Schema(description = "客户端ID")
    private String clientId;

    @NotBlank(message = "客户端名称不能为空")
    @Size(max = 200, message = "客户端名称长度不能超过200个字符")
    @Schema(description = "客户端名称(对应oauth2_registered_client.client_name)")
    private String clientName;

    @Size(max = 200, message = "客户端密钥长度不能超过200个字符")
    @Schema(description = "客户端密钥明文或密文")
    private String clientSecret;

    @Size(max = 100, message = "系统联系人姓名长度不能超过100个字符")
    @Schema(description = "系统联系人姓名")
    private String contactName;

    @Size(max = 200, message = "所属公司名称长度不能超过200个字符")
    @Schema(description = "所属公司名称")
    private String companyName;

    @Size(max = 50, message = "联系人电话长度不能超过50个字符")
    @Schema(description = "联系人电话")
    private String contactPhone;

    @Size(max = 500, message = "业务系统描述长度不能超过500个字符")
    @Schema(description = "业务系统描述/接入用途说明")
    private String description;

    @Size(max = 1000, message = "重定向跳转地址长度不能超过1000个字符")
    @Schema(description = "重定向跳转地址，多个使用英文逗号分隔")
    private String redirectUris;

    @Size(max = 1000, message = "登出重定向跳转地址长度不能超过1000个字符")
    @Schema(description = "登出重定向跳转地址，多个使用英文逗号分隔")
    private String postLogoutRedirectUris;

    @Size(max = 1000, message = "授权范围权限长度不能超过1000个字符")
    @Schema(description = "授权范围权限，多个使用英文逗号分隔，如: openid,profile,message.read")
    private String scopes;

    @Size(max = 1000, message = "允许的授权模式长度不能超过1000个字符")
    @Schema(description = "允许的授权模式，多个使用英文逗号分隔，如: authorization_code,refresh_token,client_credentials")
    private String authorizationGrantTypes;

    @Size(max = 1000, message = "客户端认证方式长度不能超过1000个字符")
    @Schema(description = "客户端认证方式，多个使用英文逗号分隔，如: client_secret_basic,client_secret_post")
    private String clientAuthenticationMethods;

    @Size(max = 10, message = "是否需要用户手动授权确认标识格式不正确")
    @Schema(description = "是否需要用户手动授权确认(仅对authorization_code模式生效)")
    private String requireAuthorizationConsent;

    @Schema(description = "访问令牌(Access Token)有效期，单位：秒(默认2小时)")
    private Integer accessTokenValidity;

    @Schema(description = "刷新令牌(Refresh Token)有效期，单位：秒(默认3天)")
    private Integer refreshTokenValidity;

    @Schema(description = "创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    @Schema(description = "发布状态")
    private boolean isPublish;
}
