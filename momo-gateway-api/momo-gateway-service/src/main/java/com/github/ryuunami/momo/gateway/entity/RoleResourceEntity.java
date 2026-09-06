package com.github.ryuunami.momo.gateway.entity;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * 角色资源关联表
 */
@Getter
@Setter
@Table(name = "auth_role_resource")
public class RoleResourceEntity {

    // 角色资源ID
    @Id
    @NotNull
    @Size(max = 50)
    @Column(value = "role_resource_id")
    private String roleResourceId;

    // 角色ID
    @Size(max = 50)
    @Column(value = "role_id")
    private String roleId;

    // 资源ID
    @Size(max = 50)
    @Column(value = "resource_id")
    private String resourceId;

}
