package com.github.ryuunami.momo.model.vo.search;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 角色查询条件
 */
@Getter
@Setter
@Schema(description = "角色查询条件")
public class RoleSearch implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "角色名称")
    private String roleName;

    @Schema(description = "角色代码")
    private String roleCode;

}
