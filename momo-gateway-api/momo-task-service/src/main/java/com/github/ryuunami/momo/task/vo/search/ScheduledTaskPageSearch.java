package com.github.ryuunami.momo.task.vo.search;

import com.github.ryuunami.momo.common.utils.PageParameter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 任务表分页查询条件
 */
@Getter
@Setter
@Schema(description = "任务表分页查询条件")
public class ScheduledTaskPageSearch extends PageParameter {

    @Schema(description = "任务名称")
    private String taskName;

    @Schema(description = "任务实例")
    private String taskInstance;

    @Schema(description = "是否已被调度器选取执行")
    private Boolean picked;

    @Schema(description = "选取执行该任务的节点/线程")
    private String pickedBy;

}
