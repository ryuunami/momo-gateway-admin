package com.github.ryuunami.momo.model.vo.search;

import com.github.ryuunami.momo.common.utils.PageParameter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 机构查询条件
 */
@Getter
@Setter
@Schema(description = "机构查询条件")
public class OrganizationPageSearch extends PageParameter {


    @Schema(description = "机构名称")
    private String orgName;

    @Schema(description = "机构代码")
    private String orgCode;

    @Schema(description = "父机构ID")
    private String parentId;

}
