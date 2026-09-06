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
 * 业务系统资源表
 */
@Getter
@Setter
@Entity
@Table(name = "auth_resource")
@EntityListeners(AuditingEntityListener.class)
public class ResourceEntity {
    // 资源ID
    @Id
    @Size(max = 32)
    @Column(name = "resource_id", nullable = false, length = 32)
    private String resourceId;

    // 资源名称
    @Size(max = 100)
    @NotNull
    @Column(name = "resource_name", nullable = false, length = 100)
    private String resourceName;

    // 资源类型：MENU, BUTTON, API
    @Size(max = 20)
    @NotNull
    @Column(name = "resource_type", nullable = false, length = 20)
    private String resourceType;

    // 资源地址、标识
    @Size(max = 255)
    @Column(name = "resource_uri")
    private String resourceUri;

    // 资源描述
    @Size(max = 255)
    @Column(name = "resource_note")
    private String resourceNote;

    // 资源图标
    @Size(max = 255)
    @Column(name = "resource_icon")
    private String resourceIcon;

    // 排序号
    @Column(name = "order_num")
    private Integer orderNum;

    // 父级资源ID
    @NotNull
    @Column(name = "parent_id", nullable = false)
    private String parentId;

    // 客户端ID
    @NotNull
    @Column(name = "client_id", nullable = false)
    private String clientId;

    // 是否启用
    @Size(max = 255)
    @NotNull
    @Column(name = "enable", nullable = false)
    private String enable;

    // 创建时间
    @CreatedDate
    @Column(name = "create_time")
    private LocalDateTime createTime;

    // 更新时间
    @LastModifiedDate
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    // 操作用户
    @Size(max = 255)
    @Column(name = "operate_user")
    private String operateUser;

}