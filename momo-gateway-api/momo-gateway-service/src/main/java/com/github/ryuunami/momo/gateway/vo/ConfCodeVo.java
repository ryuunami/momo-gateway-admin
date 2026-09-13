package com.github.ryuunami.momo.gateway.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.*;

/**
 * 码表用vo
 *
 * @author ryuunami
 * @version 1.0
 * @since 2024/1/24 18:00
 */
@Data
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Tag(name = "代码用Vo")
public class ConfCodeVo {

    @Schema(title = "代码")
    private String value;

    @Schema(title = "名称")
    private String label;

}
