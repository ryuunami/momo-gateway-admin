package com.github.ryuunami.momo.task.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 定时任务执行日志 VO
 */
@Getter
@Setter
@Schema(description = "定时任务执行日志 VO")
public class ScheduledTasksLogVo implements Serializable {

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

    @Schema(description = "本次运行的任务执行参数 (Spark 命令行参数)")
    private String jobParam;

    @Schema(description = "预计触发时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime executionTime;

    @Schema(description = "实际开始时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTime;

    @Schema(description = "实际结束时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime;

    @Schema(description = "执行耗时(毫秒)")
    private Long durationMs;

    @Schema(description = "状态 (SUCCESS, FAILED)")
    private String status;

    @Schema(description = "失败时的异常堆栈信息")
    private String errorMessage;

    @Schema(description = "创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdTime;

}
