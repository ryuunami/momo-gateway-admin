package com.github.ryuunami.momo.task.repository.executor;

import com.github.ryuunami.momo.task.vo.ScheduledEtlDbVo;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlDbPageSearch;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlDbSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 数据 ETL 用数据库 Executor 接口
 */
public interface ScheduledEtlDbExecutor {

    /**
     * 分页查询 ETL 数据库信息
     *
     * @param search 分页查询条件
     * @return 分页数据
     */
    PagedModel<ScheduledEtlDbVo> queryScheduledEtlDbPage(ScheduledEtlDbPageSearch search);

    /**
     * 查询 ETL 数据库列表
     *
     * @param search 查询条件
     * @return 列表数据
     */
    List<ScheduledEtlDbVo> queryScheduledEtlDbs(ScheduledEtlDbSearch search);

    /**
     * 查询 ETL 数据库精简选项列表（仅含 ID 与展示名称）
     *
     * @return 选项列表
     */
    List<ScheduledEtlDbVo> queryScheduledEtlDbOptions();

}
