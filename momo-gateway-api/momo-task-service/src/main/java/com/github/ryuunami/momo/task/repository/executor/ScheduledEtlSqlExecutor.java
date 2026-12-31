package com.github.ryuunami.momo.task.repository.executor;

import com.github.ryuunami.momo.task.vo.ScheduledEtlSqlVo;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlSqlPageSearch;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlSqlSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 数据 ETL 用 SQL Executor 接口
 */
public interface ScheduledEtlSqlExecutor {

    /**
     * 分页查询 ETL SQL 信息
     *
     * @param search 分页查询条件
     * @return 分页数据
     */
    PagedModel<ScheduledEtlSqlVo> queryScheduledEtlSqlPage(ScheduledEtlSqlPageSearch search);

    /**
     * 查询 ETL SQL 列表
     *
     * @param search 查询条件
     * @return 列表数据
     */
    List<ScheduledEtlSqlVo> queryScheduledEtlSqls(ScheduledEtlSqlSearch search);

}
