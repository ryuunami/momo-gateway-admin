package com.github.ryuunami.momo.task.vo.search;

import com.github.ryuunami.momo.common.utils.PageParameter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 数据 ETL 用 SQL 分页查询条件
 */
@Getter
@Setter
@Schema(description = "数据 ETL 用 SQL 分页查询条件")
public class ScheduledEtlSqlPageSearch extends PageParameter {

    @Schema(description = "SQL转换ID")
    private String convertSqlId;

    @Schema(description = "SQL转换名称")
    private String convertSqlName;

    @Schema(description = "源数据库")
    private String sourceDb;

    @Schema(description = "目标数据库")
    private String targetDb;

    @Schema(description = "目标表")
    private String targetTable;

    @Schema(description = "分组")
    private Integer groupId;

}
