package com.github.ryuunami.momo.gateway.service;

import com.github.ryuunami.momo.common.exception.CommonBadRequestException;
import com.github.ryuunami.momo.gateway.vo.ConvertRelationVo;
import com.github.ryuunami.momo.gateway.vo.search.ConvertRelationPageSearch;
import org.springframework.data.web.PagedModel;
import reactor.core.publisher.Mono;

/**
 * 转换关系信息配置服务
 *
 * @author ryuunami
 */
public interface ConfConvertRelationService {

    /**
     * 根据转换关联ID获取转换关联信息
     *
     * @param convertRelationId
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ConvertRelationVo>
     */
    Mono<ConvertRelationVo> findConvertRelationById(String convertRelationId);

    /**
     * 转换关联分页
     *
     * @param search
     * @return reactor.core.publisher.Mono<org.springframework.data.domain.Page<cn.com.eui.exchange.gateway.vo.ConvertRelationVo>>
     */
    Mono<PagedModel<ConvertRelationVo>> findConvertRelationAndPager(ConvertRelationPageSearch search);

    /**
     * 新增转换关联
     *
     * @param convertRelationVo
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ConvertRelationVo>
     */
    Mono<ConvertRelationVo> addConvertRelation(ConvertRelationVo convertRelationVo)
            throws CommonBadRequestException;

    /**
     * 保存转换关联
     *
     * @param convertRelationVo
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ConvertRelationVo>
     */
    Mono<ConvertRelationVo> saveConvertRelation(ConvertRelationVo convertRelationVo)
            throws CommonBadRequestException;

    /**
     * 删除转换关系
     *
     * @param convertRelationId
     * @return reactor.core.publisher.Mono<java.lang.Void>
     */
    Mono<Void> deleteConvertRelation(String convertRelationId);

    /**
     * 更新转换关联启用状态
     *
     * @param convertRelationId
     * @param enable
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ConvertRelationVo>
     */
    Mono<ConvertRelationVo> updateConvertRelationEnable(String convertRelationId, String enable);

}
