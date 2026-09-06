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
 * 机构表
 */
@Getter
@Setter
@Entity
@Table(name = "auth_organization")
@EntityListeners(AuditingEntityListener.class)
public class OrganizationEntity {
    // 机构ID
    @Id
    @Size(max = 50)
    @Column(name = "org_id", nullable = false, length = 50)
    private String orgId;

    // 机构名称
    @Size(max = 200)
    @NotNull
    @Column(name = "org_name", nullable = false, length = 200)
    private String orgName;

    // 机构代码
    @Size(max = 50)
    @NotNull
    @Column(name = "org_code", nullable = false, length = 50)
    private String orgCode;

    // 机构描述
    @Size(max = 500)
    @Column(name = "org_note", length = 500)
    private String orgNote;

    // 机构类型：0-单位，1-部门
    @Size(max = 1)
    @NotNull
    @Column(name = "org_type", nullable = false, length = 1)
    private String orgType;

    // 机构类型，auth_code_organization_kind，如机关、企业等
    @Size(max = 2)
    @Column(name = "org_kind", length = 2)
    private String orgKind;

    // 树路径，用于快速检索所有子节点
    @Size(max = 1000)
    @NotNull
    @Column(name = "tree_path", nullable = false, length = 1000)
    private String treePath;

    // 父机构ID
    @Size(max = 50)
    @NotNull
    @Column(name = "parent_id", nullable = false, length = 50)
    private String parentId;

    // 单位ID
    @Size(max = 50)
    @NotNull
    @Column(name = "parent_unit", nullable = false, length = 50)
    private String parentUnit;

    // 排序号
    @Column(name = "sort_order")
    private Integer sortOrder;

    // 创建时间
    @CreatedDate
    @Column(name = "create_time")
    private LocalDateTime createTime;

    // 更新时间
    @LastModifiedDate
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    // 操作人
    @Size(max = 50)
    @Column(name = "operate_user", length = 50)
    private String operateUser;

}