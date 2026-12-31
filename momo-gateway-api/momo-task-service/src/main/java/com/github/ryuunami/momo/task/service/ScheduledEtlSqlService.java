package com.github.ryuunami.momo.task.service;

import com.github.ryuunami.momo.task.vo.ScheduledEtlSqlVo;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlSqlPageSearch;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlSqlSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 数据 ETL 用 SQL 服务接口
 */
public interface ScheduledEtlSqlService {

    /**
     * 根据 ID 获取 ETL SQL 配置
     *
     * @param id SQL转换ID
     * @return SQL配置 VO
     */
    ScheduledEtlSqlVo getScheduledEtlSqlById(String id);

    /**
     * 分页查询 ETL SQL 配置
     *
     * @param search 分页查询条件
     * @return 分页数据模型
     */
    PagedModel<ScheduledEtlSqlVo> getScheduledEtlSqlPage(ScheduledEtlSqlPageSearch search);

    /**
     * 条件查询 ETL SQL 配置列表
     *
     * @param search 查询条件
     * @return SQL配置列表
     */
    List<ScheduledEtlSqlVo> getScheduledEtlSqls(ScheduledEtlSqlSearch search);

    /**
     * 新增 ETL SQL 配置
     *
     * @param vo 待新增的 SQL 配置
     * @return 新增后的 SQL 配置
     */
    ScheduledEtlSqlVo addScheduledEtlSql(ScheduledEtlSqlVo vo);

    /**
     * 更新 ETL SQL 配置
     *
     * @param vo 待更新的 SQL 配置
     */
    void saveScheduledEtlSql(ScheduledEtlSqlVo vo);

    /**
     * 删除 ETL SQL 配置
     *
     * @param id 待删除的 SQL 转换 ID
     */
    void deleteScheduledEtlSql(String id);

}
