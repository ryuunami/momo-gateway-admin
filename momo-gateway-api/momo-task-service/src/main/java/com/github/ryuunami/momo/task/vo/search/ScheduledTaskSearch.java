package com.github.ryuunami.momo.task.vo.search;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

/**
 * 任务表查询条件
 */
@Getter
@Setter
@Schema(description = "任务表查询条件")
public class ScheduledTaskSearch implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "任务名称")
    private String taskName;

    @Schema(description = "任务实例")
    private String taskInstance;

    @Schema(description = "是否已被调度器选取执行")
    private Boolean picked;

    @Schema(description = "选取执行该任务的节点/线程")
    private String pickedBy;

}
