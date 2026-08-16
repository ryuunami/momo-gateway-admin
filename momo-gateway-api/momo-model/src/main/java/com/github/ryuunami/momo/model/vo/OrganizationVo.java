package com.github.ryuunami.momo.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.Instant;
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

    @Schema(description = "机构名称")
    private String orgName;

    @Schema(description = "机构代码")
    private String orgCode;

    @Schema(description = "机构描述")
    private String orgNote;

    @Schema(description = "机构类型：0-单位，1-部门")
    private String orgType;

    @Schema(description = "机构类型，mo_code_organization_kind，如机关、企业等")
    private String orgKind;

    @Schema(description = "树路径，用于快速检索所有子节点")
    private String treePath;

    @Schema(description = "父机构ID")
    private String parentId;

    @Schema(description = "单位ID")
    private String parentUnit;

    @Schema(description = "排序号")
    private Integer sortOrder;

    @Schema(description = "创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Instant createTime;

    @Schema(description = "更新时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Instant updateTime;

    @Schema(description = "操作人")
    private String operateUser;
}
