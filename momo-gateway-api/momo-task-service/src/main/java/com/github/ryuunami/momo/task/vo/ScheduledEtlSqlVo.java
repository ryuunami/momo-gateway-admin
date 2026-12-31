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
 * 数据 ETL 用 SQL VO
 */
@Getter
@Setter
@Schema(description = "数据 ETL 用 SQL VO")
public class ScheduledEtlSqlVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "SQL转换ID")
    private String convertSqlId;

    @NotBlank(message = "SQL转换名称不能为空")
    @Schema(description = "SQL转换名称")
    private String convertSqlName;

    @Schema(description = "源数据库")
    private String sourceDb;

    @Schema(description = "源数据库SQL")
    private String sourceSql;

    @Schema(description = "目标数据库")
    private String targetDb;

    @Schema(description = "目标表")
    private String targetTable;

    @NotBlank(message = "主键字段不能为空")
    @Schema(description = "主键字段，多个逗号分隔")
    private String keyColumns;

    @Schema(description = "写入字段，多个逗号分隔")
    private String targetColumns;

    @Schema(description = "写入前执行的SQL")
    private String preSql;

    @Schema(description = "写入后执行的SQL")
    private String postSql;

    @Schema(description = "写入模式: append(附加写入)/overwrite(全覆盖)/upset(更新写入，key冲突不会报错)/delete_upset(删除不存在的，再更新写入)")
    private String writeMode;

    @Schema(description = "分组，大于等于1的整数，用于分组调度")
    private Integer groupId;

    @Schema(description = "创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    @Schema(description = "操作人")
    private String operateUser;

}
