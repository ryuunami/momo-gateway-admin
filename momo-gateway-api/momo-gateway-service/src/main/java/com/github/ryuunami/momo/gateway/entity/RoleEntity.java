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
 * 角色表
 */
@Getter
@Setter
@Table(name = "auth_role")
public class RoleEntity {

    // 角色ID
    @Id
    @NotNull
    @Size(max = 50)
    @Column(value = "role_id")
    private String roleId;

    // 角色名称
    @NotNull
    @Size(max = 100)
    @Column(value = "role_name")
    private String roleName;

    // 角色代码
    @NotNull
    @Size(max = 100)
    @Column(value = "role_code")
    private String roleCode;

    // 角色描述
    @Size(max = 200)
    @Column(value = "role_note")
    private String roleNote;

    // 是否公用，公有角色写入token，私有属于当前登录客户端才写入
    @Size(max = 1)
    @Column(value = "is_public")
    private String isPublic;

    // 客户端ID
    @Size(max = 50)
    @Column(value = "client_id")
    private String clientId;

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
