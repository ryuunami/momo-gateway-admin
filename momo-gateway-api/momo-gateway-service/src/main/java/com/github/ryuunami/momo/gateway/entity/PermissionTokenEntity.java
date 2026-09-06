package com.github.ryuunami.momo.gateway.entity;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * 业务系统令牌信息表
 */
@Getter
@Setter
@Table(name = "gateway_permission_token")
public class PermissionTokenEntity {

    // 业务系统令牌信息ID
    @Id
    @NotNull
    @Size(max = 50)
    @Column(value = "permission_token_id")
    private String permissionTokenId;

    // 业务系统ID
    @NotNull
    @Size(max = 50)
    @Column(value = "service_id")
    private String serviceId;

    // 用户ID(为空沿用原令牌信息)
    @Size(max = 50)
    @Column(value = "user_id")
    private String userId;

    // 登录ID(为空沿用原令牌信息)
    @Size(max = 100)
    @Column(value = "login_id")
    private String loginId;

    // 用户姓名(为空沿用原令牌信息)
    @Size(max = 100)
    @Column(value = "user_name")
    private String userName;

    // 机构ID(为空沿用原令牌信息)
    @Size(max = 50)
    @Column(value = "org_id")
    private String orgId;

    // 机构代码(为空沿用原令牌信息)
    @Size(max = 100)
    @Column(value = "org_code")
    private String orgCode;

    // 机构名称(为空沿用原令牌信息)
    @Size(max = 100)
    @Column(value = "org_name")
    private String orgName;

    // 角色(多个逗号分割，为空沿用原令牌信息)
    @Size(max = 200)
    @Column(value = "roles")
    private String roles;

    // 客户端ID(为空沿用原令牌信息)
    @Size(max = 50)
    @Column(value = "client_id")
    private String clientId;

    // 访问范围(多个逗号分割，为空沿用原令牌信息)
    @Size(max = 100)
    @Column(value = "scope")
    private String scope;

    // token有效期，大于10分钟
    @Column(value = "token_live_minute")
    private Integer tokenLiveMinute;

    // 是否启用
    @Size(max = 1)
    @Column(value = "enable")
    private String enable;

    // 创建时间
    @CreatedDate
    @Column(value = "create_time")
    private LocalDateTime createTime;

    // 更新时间
    @LastModifiedDate
    @Column(value = "update_time")
    private LocalDateTime updateTime;

    // 操作人
    @Size(max = 50)
    @Column(value = "operate_user")
    private String operateUser;

}
