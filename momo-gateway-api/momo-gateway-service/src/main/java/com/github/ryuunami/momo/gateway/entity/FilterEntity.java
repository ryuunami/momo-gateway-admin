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
@Table(name = "gateway_filter")
@Builder
public class FilterEntity {

    // 过滤ID
    @Id
    @NotNull
    @Size(max = 50)
    @Column(value = "filter_id")
    private String filterId;

    // 机构ID
    @Size(max = 50)
    @Column(value = "org_id")
    private String orgId;

    // 过滤类型（code_de_filter_type）
    @Size(max = 100)
    @Column(value = "filter_type")
    private String filterType;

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
