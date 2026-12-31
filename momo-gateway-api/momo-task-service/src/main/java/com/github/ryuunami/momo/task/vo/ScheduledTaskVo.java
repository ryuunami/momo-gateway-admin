package com.github.ryuunami.momo.task.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 任务表 VO
 */
@Getter
@Setter
@Schema(description = "任务表 VO")
public class ScheduledTaskVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "任务名称不能为空")
    @Schema(description = "任务名称")
    private String taskName;

    @NotBlank(message = "任务实例不能为空")
    @Schema(description = "任务实例")
    private String taskInstance;

    @Schema(description = "预计执行时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime executionTime;

    @Schema(description = "是否已被调度器选取执行")
    private Boolean picked;

    @Schema(description = "选取执行该任务的节点/线程")
    private String pickedBy;

    @Schema(description = "上次成功时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime lastSuccess;

    @Schema(description = "上次失败时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime lastFailure;

    @Schema(description = "连续失败次数")
    private Integer consecutiveFailures;

    @Schema(description = "上次心跳时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime lastHeartbeat;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "任务优先级")
    private Short priority;

}
