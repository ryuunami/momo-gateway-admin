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
 * 数据 ETL 用数据库 VO
 */
@Getter
@Setter
@Schema(description = "数据 ETL 用数据库 VO")
public class ScheduledEtlDbVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "数据库ID")
    private String convertDbId;

    @Schema(description = "数据库描述")
    private String dbDescribe;

    @NotBlank(message = "数据库类型不能为空")
    @Schema(description = "数据库类型")
    private String dbType;

    @Schema(description = "数据库IP地址")
    private String dbIp;

    @Schema(description = "数据库端口")
    private Integer dbPort;

    @Schema(description = "数据库名称")
    private String dbName;

    @Schema(description = "数据库驱动")
    private String dbDriver;

    @Schema(description = "数据库连接串")
    private String dbUrl;

    @Schema(description = "数据库登录名")
    private String dbUser;

    @Schema(description = "数据库密码")
    private String dbPassword;

    @Schema(description = "创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    @Schema(description = "操作人")
    private String operateUser;

}
