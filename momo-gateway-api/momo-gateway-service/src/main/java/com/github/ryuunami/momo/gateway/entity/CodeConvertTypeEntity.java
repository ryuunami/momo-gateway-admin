package com.github.ryuunami.momo.gateway.entity;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * 转换类型码表
 */
@Getter
@Setter
@Table(name = "gateway_code_convert_type")
public class CodeConvertTypeEntity {

    // 转换类型代码
    @Id
    @NotNull
    @Size(max = 10)
    @Column(value = "convert_type_code")
    private String convertTypeCode;

    // 转换类型名称
    @Size(max = 100)
    @Column(value = "convert_type_name")
    private String convertTypeName;

    // 是否启用
    @Size(max = 1)
    @Column(value = "enable")
    private String enable;

}
