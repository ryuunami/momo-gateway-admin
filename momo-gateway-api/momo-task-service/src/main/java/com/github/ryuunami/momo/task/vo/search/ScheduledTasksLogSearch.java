package com.github.ryuunami.momo.task.vo.search;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

/**
 * 定时任务执行日志查询条件
 */
@Getter
@Setter
@Schema(description = "定时任务执行日志查询条件")
public class ScheduledTasksLogSearch implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "日志流水号")
    private String logId;

    @Schema(description = "任务名称")
    private String taskName;

    @Schema(description = "实例 ID (对应项目的 groupId)")
    private String taskInstance;

    @Schema(description = "实例名称")
    private String taskInstanceName;

    @Schema(description = "状态 (SUCCESS, FAILED)")
    private String status;

}
