package com.github.ryuunami.momo.gateway.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;
import java.util.List;


/**
 * 业务系统固定污染源对应表
 */
@Data
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Tag(name = "机构关联信息批量修改机构关联用Vo")
public class FilterRelationOrgVo implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 机构ID
     */
    @NotBlank
    @Schema(title = "机构ID")
    private String orgId;

    /**
     * 过滤类型（code_de_filter_type）
     */
    @NotBlank
    @Schema(title = "过滤类型（code_de_filter_type）")
    private String filterType;

    /**
     * 关联ID
     */
    @NotNull
    @Schema(title = "关联ID")
    private List<String> relationIds;


}
