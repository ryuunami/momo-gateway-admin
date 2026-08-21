package com.github.ryuunami.momo.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 机构 VO
 */
@Getter
@Setter
@Schema(description = "机构 VO")
public class OrganizationVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "机构ID")
    private String orgId;

    @NotBlank(message = "机构名称不能为空")
    @Schema(description = "机构名称")
    private String orgName;

    @NotBlank(message = "机构代码不能为空")
    @Schema(description = "机构代码")
    private String orgCode;

    @Schema(description = "机构描述")
    private String orgNote;

    @NotBlank(message = "机构类型不能为空")
    @Schema(description = "机构类型：0-单位，1-部门")
    private String orgType;

    @NotBlank(message = "机构类型不能为空")
    @Schema(description = "机构类型，mo_code_organization_kind，如机关、企业等")
    private String orgKind;

    @Schema(description = "树路径，用于快速检索所有子节点")
    private String treePath;

    @NotBlank(message = "父机构ID不能为空")
    @Schema(description = "父机构ID")
    private String parentId;

    @Schema(description = "单位ID")
    private String parentUnit;

    @Schema(description = "排序号", defaultValue = "0", example = "0")
    @JsonSetter(nulls = Nulls.SKIP)
    private Integer sortOrder = 0;

    @Schema(description = "创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    @Schema(description = "操作人")
    private String operateUser;
}
