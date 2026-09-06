package com.github.ryuunami.momo.gateway.entity;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * 代码表-无关联处理方式
 */
@Getter
@Setter
@Table(name = "gateway_code_process_method")
public class CodeProcessMethodEntity {

    // 处理方法代码
    @Id
    @NotNull
    @Size(max = 2)
    @Column(value = "process_method_code")
    private String processMethodCode;

    // 处理方法名称
    @Size(max = 50)
    @Column(value = "process_method_name")
    private String processMethodName;

    // 是否启用
    @Size(max = 1)
    @Column(value = "enable")
    private String enable;

}
