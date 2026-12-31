package com.github.ryuunami.momo.task.vo.search;

import com.github.ryuunami.momo.common.utils.PageParameter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 任务代码分页查询条件
 */
@Getter
@Setter
@Schema(description = "任务代码分页查询条件")
public class ScheduledTaskCodePageSearch extends PageParameter {

    @Schema(description = "任务代码")
    private String scheduledTaskCode;

    @Schema(description = "任务名称")
    private String scheduledTaskName;

    @Schema(description = "是否启用 (1:启用 0:禁用)")
    private String enable;

}
