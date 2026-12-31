package com.github.ryuunami.momo.task.vo;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

/**
 * 任务代码 VO
 */
@Getter
@Setter
@Schema(description = "任务代码 VO")
public class ScheduledTaskCodeVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "任务代码不能为空")
    @Schema(description = "任务代码")
    private String scheduledTaskCode;

    @NotBlank(message = "任务名称不能为空")
    @Schema(description = "任务名称")
    private String scheduledTaskName;

    @Schema(description = "是否启用 (1:启用 0:禁用)", defaultValue = "1", example = "1")
    @JsonSetter(nulls = Nulls.SKIP)
    private String enable = "1";

}
