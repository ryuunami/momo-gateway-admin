package com.github.ryuunami.momo.gateway.entity;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * 过滤用机构对应业务信息表
 */
@Getter
@Setter
@Table(name = "gateway_filter_relation")
@Builder
public class FilterRelationEntity {

    // 过滤关联ID
    @Id
    @NotNull
    @Size(max = 32)
    @Column(value = "filter_relation_id")
    private String filterRelationId;

    // 机构ID
    @Size(max = 50)
    @Column(value = "org_id")
    private String orgId;

    // 过滤类型（code_de_filter_type）
    @Size(max = 100)
    @Column(value = "filter_type")
    private String filterType;

    // 关联ID
    @Size(max = 50)
    @Column(value = "relation_id")
    private String relationId;

    // 关联信息描述
    @Size(max = 200)
    @Column(value = "relation_desc")
    private String relationDesc;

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
