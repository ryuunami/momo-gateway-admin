package com.github.ryuunami.momo.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色资源关联表
 */
@Getter
@Setter
@Entity
@Table(name = "auth_role_resource")
public class RoleResourceEntity {

    // 角色资源ID
    @Id
    @Size(max = 50)
    @Column(name = "role_resource_id", nullable = false, length = 50)
    private String roleResourceId;

    // 角色ID
    @Size(max = 50)
    @Column(name = "role_id", length = 50)
    private String roleId;

    // 资源ID
    @Size(max = 50)
    @Column(name = "resource_id", length = 50)
    private String resourceId;


}