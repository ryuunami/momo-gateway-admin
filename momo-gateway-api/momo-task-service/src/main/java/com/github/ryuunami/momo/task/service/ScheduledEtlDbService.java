package com.github.ryuunami.momo.task.service;

import com.github.ryuunami.momo.task.vo.ScheduledEtlDbVo;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlDbPageSearch;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlDbSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 数据 ETL 用数据库服务接口
 */
public interface ScheduledEtlDbService {

    /**
     * 根据 ID 获取 ETL 数据库信息
     *
     * @param id 数据库ID
     * @return 数据库信息 VO
     */
    ScheduledEtlDbVo getScheduledEtlDbById(String id);

    /**
     * 分页查询 ETL 数据库信息
     *
     * @param search 分页查询条件
     * @return 分页数据模型
     */
    PagedModel<ScheduledEtlDbVo> getScheduledEtlDbPage(ScheduledEtlDbPageSearch search);

    /**
     * 条件查询 ETL 数据库列表
     *
     * @param search 查询条件
     * @return 数据库列表
     */
    List<ScheduledEtlDbVo> getScheduledEtlDbs(ScheduledEtlDbSearch search);

    /**
     * 获取全部 ETL 数据库选项列表（仅含 ID 与展示名称）
     *
     * @return 数据库选项列表
     */
    List<ScheduledEtlDbVo> getScheduledEtlDbOptions();

    /**
     * 新增 ETL 数据库
     *
     * @param vo 待新增的数据库信息
     * @return 新增后的数据库信息
     */
    ScheduledEtlDbVo addScheduledEtlDb(ScheduledEtlDbVo vo);

    /**
     * 更新 ETL 数据库
     *
     * @param vo 待更新的数据库信息
     */
    void saveScheduledEtlDb(ScheduledEtlDbVo vo);

    /**
     * 删除 ETL 数据库
     *
     * @param id 待删除的数据库ID
     */
    void deleteScheduledEtlDb(String id);

}
