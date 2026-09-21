package com.github.ryuunami.momo.gateway.controller;

import com.github.ryuunami.momo.common.utils.ResponseFlux;
import com.github.ryuunami.momo.common.utils.ResultObj;
import com.github.ryuunami.momo.gateway.service.RouteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * 路由管理控制器
 *
 * @author ryuunami
 * @version 1.0
 * @since 2023/10/17 17:11
 */
@RestController
@RequestMapping("/gateway/route")
@Slf4j
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;

    @Operation(summary = "重新加载路由", description = "从关系库重新加载到Redis中，会判定md5值是否有变化，有变化才重新加载，同时清理已下线路由")
    @PostMapping(value = "/reload")
    public Mono<ResponseEntity<ResultObj<String>>> reloadRoute() {
        return ResponseFlux.ok(routeService.reloadAndRefreshRoute());
    }

    @Operation(summary = "全部删除后加载路由",
            description = "从关系库重新加载全部路由到Redis中，会先删除所有路由再全部重新加入，用于路由组织逻辑变更")
    @PostMapping(value = "/remove/load")
    public Mono<ResponseEntity<ResultObj<String>>> removeLoadRoute() {
        return ResponseFlux.ok(routeService.deleteAndLoadRoute());
    }

    @Operation(summary = "重载单个路由", description = "重新加载单个路由，从数据库读取单个路由到redis，然后进行路由刷新，同时通知其他节点刷新路由")
    @PostMapping(value = "/reload/{serviceId}/{serviceRouteId}")
    public Mono<ResponseEntity<ResultObj<String>>> reloadSingleRoute(
            @Parameter(description = "服务ID") @PathVariable String serviceId,
            @Parameter(description = "服务路由ID") @PathVariable String serviceRouteId
    ) {
        return ResponseFlux.ok(routeService.reloadAndRefreshSingleRoute(serviceId, serviceRouteId));
    }

}
