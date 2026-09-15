package com.github.ryuunami.momo.gateway.controller;

import com.github.ryuunami.momo.common.utils.ResponseFlux;
import com.github.ryuunami.momo.common.utils.ResultObj;
import com.github.ryuunami.momo.gateway.service.RouteService;
import com.github.ryuunami.momo.gateway.vo.MessageModel;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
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
@RequestMapping("/exchange/route")
@Slf4j
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;

    @Operation(summary = "重新加载路由", description = "从关系库重新加载到Redis中，会判定md5值是否有变化，有变化才重新加载")
    @GetMapping("/reload")
    public Mono<ResponseEntity<ResultObj<MessageModel>>> reloadRoute() {
        return ResponseFlux.ok(routeService.reloadAndRefreshRoute()
                .flatMap(v -> {
                    long count = 0;
                    if (StringUtils.hasText(v)) {
                        count = v.codePoints()
                                .filter(ch -> ch == ',')
                                .count() + 1;
                    }
                    return Mono.just(MessageModel.builder()
                            .message("路由初始化成功，新增或变更路由数量：" + count).build());
                }));
    }

    @Operation(summary = "全部删除后加载路由",
            description = "从关系库重新加载全部路由到Redis中，会先删除所有路由再全部重新加入，用于路由组织逻辑变更")
    @GetMapping("/remove/load")
    public Mono<ResponseEntity<ResultObj<MessageModel>>> removeLoadRoute() {
        return ResponseFlux.ok(routeService.deleteAndLoadRoute()
                .flatMap(v -> {
                    long count = 0;
                    if (StringUtils.hasText(v)) {
                        count = v.codePoints()
                                .filter(ch -> ch == ',')
                                .count() + 1;
                    }
                    return Mono.just(MessageModel.builder()
                            .message("路由初始化成功，新增或变更路由数量：" + count).build());
                }));
    }

    @Operation(summary = "重载单个路由", description = "重新加载单个路由，就是从数据空读取单个路由到redis，然后在进行路由刷新，同时通知其他节点刷新路由")
    @GetMapping("/reload/{businessId}/{businessInterfaceId}")
    public Mono<ResponseEntity<ResultObj<MessageModel>>> reloadSingleRoute(
            @Parameter(description = "业务系统ID") @PathVariable String businessId,
            @Parameter(description = "业务理由接口ID") @PathVariable String businessInterfaceId
    ) {
        return ResponseFlux.ok(routeService.reloadAndRefreshSingleRoute(businessId, businessInterfaceId)
                .flatMap(v -> Mono.just(MessageModel.builder()
                        .message("路由初始化成功，新增或变更路由数量：1").build())));
    }

}
