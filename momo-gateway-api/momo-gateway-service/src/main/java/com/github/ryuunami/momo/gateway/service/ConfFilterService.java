package com.github.ryuunami.momo.gateway.service;

import com.github.ryuunami.momo.common.exception.CommonBadRequestException;
import com.github.ryuunami.momo.gateway.vo.FilterRelationOrgVo;
import com.github.ryuunami.momo.gateway.vo.FilterVo;
import com.github.ryuunami.momo.gateway.vo.search.FilterPageSearch;
import org.springframework.data.web.PagedModel;
import reactor.core.publisher.Mono;

/**
 * 数据过滤配置服务
 *
 * @author ryuunami
 */
public interface ConfFilterService {

    /**
     * 根据过滤ID获取过滤配置信息
     *
     * @param filterId 过滤ID
     * @return 过滤配置VO（包含关联子列表）
     */
    Mono<FilterVo> findFilterById(String filterId);

    /**
     * 过滤配置分页查询
     *
     * @param search 查询参数
     * @return 分页结果
     */
    Mono<PagedModel<FilterVo>> findFilterAndPager(FilterPageSearch search);

    /**
     * 新增过滤配置
     *
     * @param filterVo 过滤配置VO
     * @return 新增后的过滤配置VO
     */
    Mono<FilterVo> addFilter(FilterVo filterVo) throws CommonBadRequestException;

    /**
     * 组织机构过滤关联信息
     *
     * @param relations 机构过滤关联VO
     * @return 完成信号
     */
    Mono<Void> updateOrgFilterRelation(FilterRelationOrgVo relations) throws CommonBadRequestException;

    /**
     * 保存过滤配置
     *
     * @param filterVo 过滤配置VO
     * @return 保存后的过滤配置VO
     */
    Mono<FilterVo> saveFilter(FilterVo filterVo) throws CommonBadRequestException;

    /**
     * 删除过滤配置
     *
     * @param filterId 过滤ID
     * @return 完成信号
     */
    Mono<Void> deleteFilter(String filterId);

    /**
     * 更新过滤配置启用状态
     *
     * @param filterId 过滤ID
     * @param enable   是否启用（0：禁用，1：启用）
     * @return 更新后的过滤配置VO
     */
    Mono<FilterVo> updateFilterEnable(String filterId, String enable);
}
