package com.github.ryuunami.momo.gateway.service;

import com.github.ryuunami.momo.common.exception.CommonBadRequestException;
import com.github.ryuunami.momo.common.exception.CommonUnprocessableEntityException;
import com.github.ryuunami.momo.gateway.vo.*;
import com.github.ryuunami.momo.gateway.vo.search.ServiceRoutePageSearch;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 系统接口服务类
 * 含请求头、请求参数、请求路径、请求体、响应体
 *
 * @author ryuunami
 * @version 1.0
 * @since 2023/11/8 16:25
 */
public interface ConfRouteService {

    /**
     * 根据ID查找接口信息
     *
     * @param serviceRouteId
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRouteVo>
     */
    Mono<ServiceRouteVo> findServiceRouteById(String serviceRouteId);

    /**
     * 接口信息分页
     *
     * @param search
     * @return reactor.core.publisher.Mono<Page < cn.com.eui.exchange.gateway.vo.ServiceRouteVo>>
     * @author ryuunami
     * @since 2023/11/10 16:13
     */
    Mono<PagedModel<ServiceRouteVo>> findServiceRouteAndPager(ServiceRoutePageSearch search);

    /**
     * 根据业务系统ID查询接口
     *
     * @param serviceId
     * @author ryuunami
     * @return reactor.core.publisher.Mono<ServiceRouteVo>>
     */
    Mono<List<ServiceRouteVo>> findServiceRouteByServiceId(String serviceId);

    /**
     * 新增接口信息
     *
     * @param serviceRouteVo
     * @return reactor.core.publisher.Mono<java.lang.Void>
     * @author ryuunami
     */
    Mono<ServiceRouteVo> addServiceRoute(ServiceRouteVo serviceRouteVo)
            throws CommonBadRequestException;

    /**
     * 保存接口信息
     *
     * @param serviceRouteVo
     * @return reactor.core.publisher.Mono<java.lang.Void>
     * @author ryuunami
     */
    Mono<ServiceRouteVo> saveServiceRoute(ServiceRouteVo serviceRouteVo)
            throws CommonBadRequestException;

    /**
     * 删除接口信息
     *
     * @param serviceRouteId
     * @return reactor.core.publisher.Mono<java.lang.Void>
     * @author ryuunami
     */
    Mono<Void> deleteServiceRoute(String serviceRouteId) throws CommonUnprocessableEntityException;

    /**
     * 修改接口状态
     *
     * @param serviceRouteId
     * @param enable
     * @author ryuunami
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.BusinessVo>
     */
    Mono<ServiceRouteVo> updateServiceRouteEnable(String serviceRouteId, String enable);
    /**
     * 根据请求头ID取得请求头信息
     *
     * @param serviceRouteHeaderId
     * @author ryuunami
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRouteHeaderVo>
     */
    Mono<ServiceRouteHeaderVo> findHeaderById(String serviceRouteHeaderId);

    /**
     * 根据业务接口ID查询接口Header信息
     *
     * @param serviceRouteId
     * @return reactor.core.publisher.Mono<java.util.List < cn.com.eui.exchange.gateway.vo.ServiceRouteHeaderVo>>
     * @author ryuunami
     */
    Mono<List<ServiceRouteHeaderVo>> findHeaderByServiceRouteId(String serviceRouteId);

    /**
     * 新增接口Header信息
     *
     * @param headerVo
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRouteHeaderVo>
     * @author ryuunami
     */
    Mono<ServiceRouteHeaderVo> addHeader(ServiceRouteHeaderVo headerVo);

    /**
     * 保存接口Header信息
     *
     * @param headerVo
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRouteHeaderVo>
     * @author ryuunami
     */
    Mono<ServiceRouteHeaderVo> saveHeader(ServiceRouteHeaderVo headerVo);

    /**
     * 删除接口Header信息
     *
     * @param serviceRouteHeaderId
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRouteHeaderVo>
     * @author ryuunami
     */
    Mono<Void> deleteHeader(String serviceRouteHeaderId);

    /**
     * 根据请求路径ID取得请路径头信息
     *
     * @param serviceRoutePathId
     * @author ryuunami
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRoutePathVo>
     */
    Mono<ServiceRoutePathVo> findPathById(String serviceRoutePathId);

    /**
     * 根据业务接口ID查询接口Path信息
     *
     * @param serviceRouteId
     * @return reactor.core.publisher.Mono<java.util.List < cn.com.eui.exchange.gateway.vo.ServiceRoutePathVo>>
     * @author ryuunami
     */
    Mono<List<ServiceRoutePathVo>> findPathByServiceRouteId(String serviceRouteId);

    /**
     * 新增Path信息
     *
     * @param pathVo
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRoutePathVo>
     * @author ryuunami
     */
    Mono<ServiceRoutePathVo> addPath(ServiceRoutePathVo pathVo);

    /**
     * 保存Path信息
     *
     * @param pathVo
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRoutePathVo>
     * @author ryuunami
     */
    Mono<ServiceRoutePathVo> savePath(ServiceRoutePathVo pathVo);

    /**
     * 删除Path信息
     *
     * @param serviceRoutePathId
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRoutePathVo>
     * @author ryuunami
     */
    Mono<Void> deletePath(String serviceRoutePathId);

    /**
     * 根据请求路径ID取得请求参数信息
     *
     * @param serviceRouteParamId
     * @author ryuunami
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRouteParamVo>
     */
    Mono<ServiceRouteParamVo> findParamById(String serviceRouteParamId);

    /**
     * 根据业务接口ID查询接口Param信息
     *
     * @param serviceRouteId
     * @return reactor.core.publisher.Mono<java.util.List < cn.com.eui.exchange.gateway.vo.ServiceRouteParamVo>>
     * @author ryuunami
     */
    Mono<List<ServiceRouteParamVo>> findParamByServiceRouteId(String serviceRouteId);

    /**
     * 新增Param信息
     *
     * @param paramVo
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRouteParamVo>
     * @author ryuunami
     */
    Mono<ServiceRouteParamVo> addParam(ServiceRouteParamVo paramVo);

    /**
     * 保存Param信息
     *
     * @param paramVo
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRouteParamVo>
     * @author ryuunami
     */
    Mono<ServiceRouteParamVo> saveParam(ServiceRouteParamVo paramVo);

    /**
     * 删除Param信息
     *
     * @param serviceRouteParamId
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRouteParamVo>
     * @author ryuunami
     */
    Mono<Void> deleteParam(String serviceRouteParamId);

    /**
     * 根据请求体ID取得请求体信息
     *
     * @param serviceRouteRequestId
     * @author ryuunami
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRouteRequestVo>
     */
    Mono<ServiceRouteRequestVo> findRequestById(String serviceRouteRequestId);

    /**
     * 根据业务接口ID查询接口Request信息
     *
     * @param serviceRouteId
     * @return reactor.core.publisher.Mono<java.util.List < cn.com.eui.exchange.gateway.vo.ServiceRouteRequestVo>>
     * @author ryuunami
     */
    Mono<List<ServiceRouteRequestVo>> findRequestByServiceRouteId(String serviceRouteId);

    /**
     * 新增Request信息
     *
     * @param requestVo
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRouteRequestVo>
     * @author ryuunami
     */
    Mono<ServiceRouteRequestVo> addRequest(ServiceRouteRequestVo requestVo);

    /**
     * 保存Request信息
     *
     * @param requestVo
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRouteRequestVo>
     * @author ryuunami
     */
    Mono<ServiceRouteRequestVo> saveRequest(ServiceRouteRequestVo requestVo);

    /**
     * 删除Request信息
     *
     * @param serviceRouteHeaderId
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRouteRequestVo>
     * @author ryuunami
     */
    Mono<Void> deleteRequest(String serviceRouteHeaderId);

    /**
     * 根据请响应ID取得请路响应信息
     *
     * @param serviceRouteResponseId
     * @author ryuunami
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRouteResponseVo>
     */
    Mono<ServiceRouteResponseVo> findResponseById(String serviceRouteResponseId);

    /**
     * 根据业务接口ID查询接口Response信息
     *
     * @param serviceRouteId
     * @return reactor.core.publisher.Mono<java.util.List < cn.com.eui.exchange.gateway.vo.ServiceRouteResponseVo>>
     * @author ryuunami
     */
    Mono<List<ServiceRouteResponseVo>> findResponseByServiceRouteId(String serviceRouteId);

    /**
     * 新增Response信息
     *
     * @param responseVo
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRouteResponseVo>
     * @author ryuunami
     */
    Mono<ServiceRouteResponseVo> addResponse(ServiceRouteResponseVo responseVo);

    /**
     * 保存Response信息
     *
     * @param responseVo
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRouteResponseVo>
     * @author ryuunami
     */
    Mono<ServiceRouteResponseVo> saveResponse(ServiceRouteResponseVo responseVo);

    /**
     * 删除Response信息
     *
     * @param serviceRouteHeaderId
     * @return reactor.core.publisher.Mono<cn.com.eui.exchange.gateway.vo.ServiceRouteResponseVo>
     * @author ryuunami
     */
    Mono<Void> deleteResponse(String serviceRouteHeaderId);

    /**
     * 根据接口ID查询Filter信息
     * @param serviceRouteFilterId
     * @return
     */
    Mono<ServiceRouteFilterVo> findFilterById(String serviceRouteFilterId);
    /**
     * 根据业务接口ID查询接口Filter信息
     * @param serviceRouteId
     * @return
     */
    Mono<List<ServiceRouteFilterVo>> findFilterByServiceRouteId(String serviceRouteId);

    /**
     * 新增接口Filter信息
     * @param filterVo
     * @return
     */
    Mono<ServiceRouteFilterVo> addFilter(ServiceRouteFilterVo filterVo);

    /**
     * 保存接口Filter信息
     * @param filterVo
     * @return
     */
    Mono<ServiceRouteFilterVo> saveFilter(ServiceRouteFilterVo filterVo);

    /**
     * 删除接口Filter信息
     * @param serviceRouteFilterId
     * @return
     */
    Mono<Void> deleteFilter(String serviceRouteFilterId);

}
