package com.github.ryuunami.momo.gateway.service;

import com.github.ryuunami.momo.common.exception.CommonBadRequestException;
import com.github.ryuunami.momo.gateway.vo.FilterRelationOrgVo;
import com.github.ryuunami.momo.gateway.vo.FilterRelationVo;
import com.github.ryuunami.momo.gateway.vo.search.FilterRelationPageSearch;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import reactor.core.publisher.Mono;

/**
 * 数据过滤关联信息配置服务
 *
 * @author ryuunami
 */
public interface ConfFilterRelationService {

    /**
     * 根据过滤关联ID获取过滤关联信息
     *
     * @param filterRelationId
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.FilterRelationVo>
     */
    Mono<FilterRelationVo> findFilterRelationById(String filterRelationId);

    /**
     * 过滤关联分页
     *
     * @param search
     * @return reactor.core.publisher.Mono<org.springframework.data.domain.Page<cn.com.eui.exchange.gateway.vo.FilterRelationVo>>
     */
    Mono<PagedModel<FilterRelationVo>> findFilterRelationAndPager(FilterRelationPageSearch search);

    /**
     * 新增过滤关联
     *
     * @param filterRelationVo
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.FilterRelationVo>
     */
    Mono<FilterRelationVo> addFilterRelation(FilterRelationVo filterRelationVo)
            throws CommonBadRequestException;

    /**
     * 新增过滤关联
     *
     * @param relations
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.FilterRelationVo>
     */
    Mono<Void> updateOrganFilterRelation(FilterRelationOrgVo relations)
            throws CommonBadRequestException;

    /**
     * 保存过滤关联
     *
     * @param filterRelationVo
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.FilterRelationVo>
     */
    Mono<FilterRelationVo> saveFilterRelation(FilterRelationVo filterRelationVo)
            throws CommonBadRequestException;

    /**
     * 删除过滤关系
     *
     * @param filterRelationId
     * @return reactor.core.publisher.Mono<java.lang.Void>
     */
    Mono<Void> deleteFilterRelation(String filterRelationId);

    /**
     * 更新过滤关联启用状态
     *
     * @param filterRelationId
     * @param enable
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.FilterRelationVo>
     */
    Mono<FilterRelationVo> updateFilterRelationEnable(String filterRelationId, String enable);
}
