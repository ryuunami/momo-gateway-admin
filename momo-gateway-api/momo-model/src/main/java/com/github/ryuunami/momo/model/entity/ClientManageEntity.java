package com.github.ryuunami.momo.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 客户端管理表
 */
@Getter
@Setter
@Entity
@Table(name = "auth_client_manage")
@EntityListeners(AuditingEntityListener.class)
public class ClientManageEntity {
    // 客户端管理ID
    @Id
    @Size(max = 50)
    @Column(name = "client_manage_id", nullable = false, length = 50)
    private String clientManageId;

    // 客户端ID
    @Size(max = 100)
    @NotNull
    @Column(name = "client_id", nullable = false, length = 100)
    private String clientId;

    // 客户端名称(对应oauth2_registered_client.client_name)
    @Size(max = 200)
    @NotNull
    @Column(name = "client_name", nullable = false, length = 200)
    private String clientName;

    // 客户端密钥明文或密文
    @Size(max = 200)
    @NotNull
    @Column(name = "client_secret", nullable = false, length = 200)
    private String clientSecret;

    // 系统联系人姓名
    @Size(max = 100)
    @Column(name = "contact_name", length = 100)
    private String contactName;

    // 所属公司名称
    @Size(max = 200)
    @Column(name = "company_name", length = 200)
    private String companyName;

    // 联系人电话
    @Size(max = 50)
    @Column(name = "contact_phone", length = 50)
    private String contactPhone;

    // 业务系统描述/接入用途说明
    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    // 重定向跳转地址，多个使用英文逗号分隔
    @Size(max = 1000)
    @Column(name = "redirect_uris", length = 1000)
    private String redirectUris;

    // 登出重定向跳转地址，多个使用英文逗号分隔
    @Size(max = 1000)
    @Column(name = "post_logout_redirect_uris", length = 1000)
    private String postLogoutRedirectUris;

    // 授权范围权限，多个使用英文逗号分隔，如: openid,profile,message.read
    @Size(max = 1000)
    @Column(name = "scopes", length = 1000)
    private String scopes;

    // 允许的授权模式，多个使用英文逗号分隔，如: authorization_code,refresh_token,client_credentials
    @Size(max = 1000)
    @Column(name = "authorization_grant_types", length = 1000)
    private String authorizationGrantTypes;

    // 客户端认证方式，多个使用英文逗号分隔，如: client_secret_basic,client_secret_post
    @Size(max = 1000)
    @Column(name = "client_authentication_methods", length = 1000)
    private String clientAuthenticationMethods;

    // 是否需要用户手动授权确认(仅对authorization_code模式生效)
    @Size(max = 1)
    @Column(name = "require_authorization_consent", length = 1)
    private String requireAuthorizationConsent;

    // 访问令牌(Access Token)有效期，单位：秒(默认2小时)
    @Column(name = "access_token_validity")
    private Integer accessTokenValidity;

    // 刷新令牌(Refresh Token)有效期，单位：秒(默认3天)
    @Column(name = "refresh_token_validity")
    private Integer refreshTokenValidity;

    // 创建时间
    @CreatedDate
    @Column(name = "create_time")
    private LocalDateTime createTime;

    // 更新时间
    @LastModifiedDate
    @Column(name = "update_time")
    private LocalDateTime updateTime;

}