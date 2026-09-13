package com.github.ryuunami.momo.gateway.vo.search;

import com.github.ryuunami.momo.common.utils.PageParameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.*;


/**
 * 业务系统固定污染源对应表
 */
@Data
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper=false)
@Tag(name = "机构关联信息表查询Vo")
public class FilterRelationPageSearch extends PageParameter {

    /**
     * 机构ID
     */
    @Schema(title = "机构ID")
    private String orgId;

    /**
     * 过滤类型
     */
    @Schema(title = "过滤类型")
    private String filterType;

    /**
     * 关联ID
     */
    @Schema(title = "关联ID")
    private String relationId;

    /**
     * 关联信息描述
     */
    @Schema(title = "关联信息描述")
    private String relationDesc;

}
