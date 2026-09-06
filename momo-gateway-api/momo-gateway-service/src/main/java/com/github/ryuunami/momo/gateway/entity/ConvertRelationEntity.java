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
 * ID关联表
 */
@Getter
@Setter
@Table(name = "gateway_convert_relation")
public class ConvertRelationEntity {

    // 转换关联ID
    @Id
    @NotNull
    @Size(max = 50)
    @Column(value = "convert_relation_id")
    private String convertRelationId;

    // 原ID
    @NotNull
    @Size(max = 100)
    @Column(value = "source_id")
    private String sourceId;

    // 原名称
    @Size(max = 200)
    @Column(value = "source_name")
    private String sourceName;

    // 目标ID
    @NotNull
    @Size(max = 100)
    @Column(value = "target_id")
    private String targetId;

    // 目标名称
    @Size(max = 200)
    @Column(value = "target_name")
    private String targetName;

    // 转换类型
    @NotNull
    @Size(max = 10)
    @Column(value = "convert_type")
    private String convertType;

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
