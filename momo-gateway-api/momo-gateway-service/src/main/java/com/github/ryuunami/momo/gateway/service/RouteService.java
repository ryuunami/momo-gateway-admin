package com.github.ryuunami.momo.gateway.service;

import com.github.ryuunami.momo.gateway.model.RouteModel;
import org.springframework.cloud.gateway.route.RouteDefinition;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 路由操作相关服务
 * 如路由加载、生成、刷新、删除等
 * @author ryuunami
 */
public interface RouteService {

    /**
     * 从数据库加载全部路由信息
     *
     * @author bo.liu
     * @since 2023/10/20 14:15
     * @return reactor.core.publisher.Mono<java.lang.String>
     */
    Mono<String> reloadRoute();

    /**
     * 从数据库加载单个路由信息
     *
     * @author bo.liu
     * @since 2023/10/20 14:15
     * @return reactor.core.publisher.Mono<java.lang.String>
     */
    Mono<String> reloadRoute(String businessId, String businessInterfaceId);


    /**
     * 路由信息提取
     * @author bo.liu
     * @Date 15:44 2025/8/11
     * @Param
     * @return
     **/
    Mono<List<RouteModel>> getRouteModels(String serviceId, String serviceRouteId);
    /**
     * 先删除所有路由，在增加，用户路由立即修改后，从新加载路由
     *
     * @author bo.liu
     * @since 2023/10/27 11:03
     * @return reactor.core.publisher.Mono<java.lang.String>
     */
    Mono<String> deleteAllAndLoadRoute();

    /**
     * 数据库路由模型转换成gateway路由对象
     * 生成的路由中，第一条是主路由，路由md5信息由第一条确定
     * @param route
     * @author bo.liu
     * @since 2023/10/20 14:17
     * @return org.springframework.cloud.gateway.route.RouteDefinition
     */
    public List<RouteDefinition> convertRoute(RouteModel route);

    /**
     * 提取并刷新路由
     *
     * @author bo.liu
     * @since 2023/10/20 14:18
     * @return reactor.core.publisher.Mono<java.lang.String>
     */
    Mono<String> reloadAndRefreshRoute();

    /**
     * 提取并刷新单个路由
     *
     * @author bo.liu
     * @since 2023/10/20 14:18
     * @return reactor.core.publisher.Mono<java.lang.String>
     */
    Mono<String> reloadAndRefreshSingleRoute(String businessId, String businessInterfaceId);

    /**
     * 删除并重新加载路由
     * @return
     */
    Mono<String> deleteAndLoadRoute();

    /**
     * 刷新路由
     *
     * @param byMetadata
     * @author bo.liu
     * @since 2023/10/20 14:18
     * @return reactor.core.publisher.Mono<java.lang.Void>
     */
    Mono<Void> refresh(List<String> byMetadata);
}
