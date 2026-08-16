package com.github.ryuunami.momo.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;

/**
 * 客户端管理 VO
 */
@Getter
@Setter
@Schema(description = "客户端管理 VO")
public class ClientManageVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "客户端管理ID")
    private String clientManageId;

    @Schema(description = "客户端ID")
    private String clientId;

    @Schema(description = "客户端名称(对应oauth2_registered_client.client_name)")
    private String clientName;

    @Schema(description = "客户端密钥明文或密文")
    private String clientSecret;

    @Schema(description = "系统联系人姓名")
    private String contactName;

    @Schema(description = "所属公司名称")
    private String companyName;

    @Schema(description = "联系人电话")
    private String contactPhone;

    @Schema(description = "业务系统描述/接入用途说明")
    private String description;

    @Schema(description = "重定向跳转地址，多个使用英文逗号分隔")
    private String redirectUris;

    @Schema(description = "登出重定向跳转地址，多个使用英文逗号分隔")
    private String postLogoutRedirectUris;

    @Schema(description = "授权范围权限，多个使用英文逗号分隔，如: openid,profile,message.read")
    private String scopes;

    @Schema(description = "允许的授权模式，多个使用英文逗号分隔，如: authorization_code,refresh_token,client_credentials")
    private String authorizationGrantTypes;

    @Schema(description = "客户端认证方式，多个使用英文逗号分隔，如: client_secret_basic,client_secret_post")
    private String clientAuthenticationMethods;

    @Schema(description = "是否需要用户手动授权确认(仅对authorization_code模式生效)")
    private String requireAuthorizationConsent;

    @Schema(description = "访问令牌(Access Token)有效期，单位：秒(默认2小时)")
    private Integer accessTokenValidity;

    @Schema(description = "刷新令牌(Refresh Token)有效期，单位：秒(默认3天)")
    private Integer refreshTokenValidity;

    @Schema(description = "创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Instant createTime;

    @Schema(description = "更新时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Instant updateTime;
}
