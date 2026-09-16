package com.github.ryuunami.momo.gateway.vo.search;

import com.github.ryuunami.momo.common.utils.PageParameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.*;

/**
 * 过滤配置表查询Vo
 */
@Data
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Tag(name = "过滤配置表查询Vo")
public class FilterPageSearch extends PageParameter {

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
     * 是否启用
     */
    @Schema(title = "是否启用")
    private String enable;

}
