package com.github.ryuunami.momo.gateway.vo.search;

import com.github.ryuunami.momo.common.utils.PageParameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.*;

/**
 * 转换关联信息表查询Vo
 */
@Data
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Tag(name = "转换关联信息表查询Vo")
public class ConvertRelationPageSearch extends PageParameter {

    @Schema(title = "转换类型")
    private String convertType;

    @Schema(description = "原ID")
    private String sourceId;

    @Schema(description = "原名称")
    private String sourceName;

    @Schema(description = "目标ID")
    private String targetId;

    @Schema(description = "目标名称")
    private String targetName;

    @Schema(description = "是否启用")
    private String enable;

}
