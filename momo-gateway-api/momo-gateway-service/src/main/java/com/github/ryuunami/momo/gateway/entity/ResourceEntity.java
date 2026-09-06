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
 * 业务系统资源表
 */
@Getter
@Setter
@Table(name = "auth_resource")
public class ResourceEntity {

    // 资源ID
    @Id
    @NotNull
    @Size(max = 50)
    @Column(value = "resource_id")
    private String resourceId;

    // 资源名称
    @NotNull
    @Size(max = 100)
    @Column(value = "resource_name")
    private String resourceName;

    // 资源类型：MENU, BUTTON, API
    @NotNull
    @Size(max = 20)
    @Column(value = "resource_type")
    private String resourceType;

    // 资源地址、标识
    @Size(max = 255)
    @Column(value = "resource_uri")
    private String resourceUri;

    // 资源描述
    @Size(max = 255)
    @Column(value = "resource_note")
    private String resourceNote;

    // 资源图标
    @Size(max = 255)
    @Column(value = "resource_icon")
    private String resourceIcon;

    // 排序号
    @Column(value = "order_num")
    private Integer orderNum;

    // 父级资源ID
    @NotNull
    @Size(max = 50)
    @Column(value = "parent_id")
    private String parentId;

    // 客户端ID
    @NotNull
    @Size(max = 50)
    @Column(value = "client_id")
    private String clientId;

    // 是否启用
    @NotNull
    @Size(max = 255)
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

    // 操作用户
    @Size(max = 255)
    @Column(value = "operate_user")
    private String operateUser;

}
