package com.github.ryuunami.momo.task.vo.search;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

/**
 * 数据 ETL 用数据库查询条件
 */
@Getter
@Setter
@Schema(description = "数据 ETL 用数据库查询条件")
public class ScheduledEtlDbSearch implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "数据库ID")
    private String convertDbId;

    @Schema(description = "数据库描述")
    private String dbDescribe;

    @Schema(description = "数据库类型")
    private String dbType;

    @Schema(description = "数据库名称")
    private String dbName;

}
