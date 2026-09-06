package com.github.ryuunami.momo.gateway.entity;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * 机构对应类型代码表
 */
@Getter
@Setter
@Table(name = "gateway_code_filter_type")
public class CodeFilterTypeEntity {

    // 过滤类型代码
    @Id
    @NotNull
    @Size(max = 10)
    @Column(value = "filter_type_code")
    private String filterTypeCode;

    // 过滤类型名称
    @Size(max = 100)
    @Column(value = "filter_type_name")
    private String filterTypeName;

    // 是否启用
    @Size(max = 1)
    @Column(value = "enable")
    private String enable;

}
