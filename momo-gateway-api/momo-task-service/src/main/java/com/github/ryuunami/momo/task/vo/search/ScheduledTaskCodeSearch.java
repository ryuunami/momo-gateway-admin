package com.github.ryuunami.momo.task.vo.search;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

/**
 * 任务代码查询条件
 */
@Getter
@Setter
@Schema(description = "任务代码查询条件")
public class ScheduledTaskCodeSearch implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "任务代码")
    private String scheduledTaskCode;

    @Schema(description = "任务名称")
    private String scheduledTaskName;

    @Schema(description = "是否启用 (1:启用 0:禁用)")
    private String enable;

}
