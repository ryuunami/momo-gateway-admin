package com.github.ryuunami.momo.gateway.service;

import reactor.core.publisher.Mono;

import java.util.Set;

/**
 * 交换缓存服务
 * 用于和初始化及更新和业务系统间的关系缓存
 *
 * @author ryuunami
 */
public interface GatewayCacheService {

    /**
     * 增加ID转换用缓存
     *
     * @return reactor.core.publisher.Mono<java.lang.Void>
     */
    Mono<Void> addConvertCache();

    /**
     * 增加数据过滤用缓存
     *
     * @return reactor.core.publisher.Mono<java.lang.Void>
     */
    Mono<Void> addFilterCache();

    /**
     * 删除服务令牌缓存
     *
     * @param serviceId
     */
    Mono<Void> removeServiceTokenCache(String serviceId);

    /**
     * 从缓存中取得对应值
     *
     * @param convertType  业务ID
     * @param originValue 原值
     * @return reactor.core.publisher.Mono<java.lang.String>
     */
    Mono<String> getConvertFromCache(String convertType, String originValue);

    /**
     * 从缓存或数据库中取得对应关系
     * @param filterType  过滤类型
     * @param orgId 机构ID
     * @return reactor.core.publisher.Mono<java.util.Set < java.lang.String>>
     */
    Mono<Set<String>> getFilterFromCache(String filterType, String orgId);



}
