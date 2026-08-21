package com.github.ryuunami.momo.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

/**
 * 精简角色信息 VO（Record）
 *
 * @param roleId   角色ID
 * @param roleCode 角色代码
 * @param roleName 角色名称
 * @author ryuunami
 */
@Schema(description = "精简角色信息 VO")
public record RoleTidyVo(
        @Schema(description = "角色ID") String roleId,
        @Schema(description = "角色代码") String roleCode,
        @Schema(description = "角色名称") String roleName
) implements Serializable {
}
