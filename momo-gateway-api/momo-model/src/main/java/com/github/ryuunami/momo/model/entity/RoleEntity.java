package com.github.ryuunami.momo.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;


/**
 * 角色表
 */
@Getter
@Setter
@Entity
@Table(name = "mo_role")
public class RoleEntity {
    // 角色ID
    @Id
    @Size(max = 50)
    @Column(name = "role_id", nullable = false, length = 50)
    private String roleId;

    // 角色名称
    @Size(max = 100)
    @NotNull
    @Column(name = "role_name", nullable = false, length = 100)
    private String roleName;

    // 角色代码
    @Size(max = 100)
    @NotNull
    @Column(name = "role_code", nullable = false, length = 100)
    private String roleCode;

    // 角色描述
    @Size(max = 200)
    @Column(name = "role_note", length = 200)
    private String roleNote;

    // 是否公用，公有角色写入token，私有属于当前登录客户端才写入
    @Size(max = 1)
    @Column(name = "is_public", length = 1)
    private String isPublic;

    // 客户端ID
    @Size(max = 50)
    @Column(name = "client_id", length = 50)
    private String clientId;

    // 是否启用
    @Size(max = 1)
    @Column(name = "enable", length = 1)
    private String enable;

    // 创建时间
    @Column(name = "create_time")
    private LocalDateTime createTime;

    // 更新时间
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    // 操作人
    @Size(max = 50)
    @Column(name = "operate_user", length = 50)
    private String operateUser;

}