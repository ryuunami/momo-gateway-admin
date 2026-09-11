package com.github.ryuunami.momo.gateway.service;

import com.github.ryuunami.momo.common.exception.CommonBadRequestException;
import com.github.ryuunami.momo.common.exception.CommonUnprocessableEntityException;
import com.github.ryuunami.momo.gateway.vo.PermissionTokenVo;
import com.github.ryuunami.momo.gateway.vo.ServiceVo;
import com.github.ryuunami.momo.gateway.vo.search.ServicePageSearch;
import com.github.ryuunami.momo.gateway.vo.search.ServiceSearch;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 业务系统服务接口
 * 含子业务系统、系统权限配置
 *
 * @author ryuunami
 */
public interface ServiceService {

    /**
     * 根据业务系统ID查询业务系统信息
     *
     * @param serviceId
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceVo>
     */
    Mono<ServiceVo> findServiceById(String serviceId);

    /**
     * 业务系统分页查询
     *
     * @param search
     * @return reactor.core.publisher.Mono<org.springframework.data.domain.Page < cn.com.eui.exchange.gateway.vo.ServiceVo>>
     */
    Mono<PagedModel<ServiceVo>> findServiceAndPager(ServicePageSearch search);

    /**
     * 取得所有业务系统
     *
     * @param enable
     * @return reactor.core.publisher.Mono<java.util.List<cn.com.eui.exchange.gateway.vo.ServiceVo>>
     */
    Mono<List<ServiceVo>> findServiceAll(String enable);

    /**
     * 增加业务系统
     *
     * @param businessVo
     * @return reactor.core.publisher.Mono<java.lang.Void>
     */
    Mono<ServiceVo> addService(ServiceVo businessVo) throws CommonBadRequestException;

    /**
     * 保存业务系统
     * 用于修改
     *
     * @param businessVo
     * @return reactor.core.publisher.Mono<java.lang.Void>
     */
    Mono<ServiceVo> saveService(ServiceVo businessVo) throws CommonBadRequestException;

    /**
     * 删除业务系统
     *
     * @param serviceId
     * @return reactor.core.publisher.Mono<java.lang.Void>
     */
    Mono<Void> deleteService(String serviceId) throws CommonUnprocessableEntityException;

    /**
     * 变更业务系统状态
     *
     * @param serviceId
     * @param enable
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceVo>
     */
    Mono<ServiceVo> updateServiceEnable(String serviceId, String enable);


    /**
     * 根据业务系统ID查找业务系统公用令牌信息
     *
     * @param serviceId
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.PermissionTokenVo>
     */
    Mono<PermissionTokenVo> findTokenByServiceId(String serviceId);

    /**
     * 根据业务系统令牌ID查找业务系统公用令牌信息
     *
     * @param exchangeTokenId
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.PermissionTokenVo>
     */
    Mono<PermissionTokenVo> findTokenByPermissionTokenId(String exchangeTokenId);

    /**
     * 增加业务系统令牌信息
     *
     * @param tokenVo
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.PermissionTokenVo>
     */
    Mono<PermissionTokenVo> addToken(PermissionTokenVo tokenVo) throws CommonUnprocessableEntityException;

    /**
     * 保存业务系统令牌信息
     *
     * @param tokenVo
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.PermissionTokenVo>
     */
    Mono<PermissionTokenVo> saveToken(PermissionTokenVo tokenVo) throws CommonBadRequestException;

    /**
     * 删除业务系统令牌信息
     *
     * @param exchangeTokenId
     * @return reactor.core.publisher.Mono<java.lang.Void>
     */
    Mono<Void> deleteToken(String exchangeTokenId);
}
