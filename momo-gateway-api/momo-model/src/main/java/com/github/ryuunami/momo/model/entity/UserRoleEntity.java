package com.github.ryuunami.momo.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户角色关联表
 */
@Getter
@Setter
@Entity
@Table(name = "auth_user_role")
public class UserRoleEntity {
    // 用户角色ID
    @Id
    @Size(max = 50)
    @Column(name = "user_role_id", nullable = false, length = 50)
    private String userRoleId;

    // 用户ID
    @Size(max = 50)
    @Column(name = "user_id", length = 50)
    private String userId;

    // 角色ID
    @Size(max = 50)
    @Column(name = "role_id", length = 50)
    private String roleId;


}