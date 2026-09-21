package com.github.ryuunami.momo.gateway.controller;

import com.github.ryuunami.momo.common.utils.ResponseFlux;
import com.github.ryuunami.momo.gateway.service.GatewayCacheService;
import com.github.ryuunami.momo.gateway.service.ResourceRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

/**
 * 缓存Controller
 *
 * @author ryuunami
 */
@RestController
@RequestMapping("/gateway/cache")
@Slf4j
@RequiredArgsConstructor
public class GatewayCacheController {

    private final GatewayCacheService gatewayCacheService;

    private final ResourceRoleService resourceRoleService;

    @Operation(summary = "初始化转换缓存信息", description = "初始化转换缓存信息")
    @PostMapping("/init/convert")
    public Mono<ResponseEntity<Void>> initConvertCache() {
        return ResponseFlux.noContent(gatewayCacheService.addConvertCache());
    }

    @Operation(summary = "删除服务令牌缓存", description = "删除服务令牌缓存")
    @DeleteMapping(value = {"/service/token/{serviceId}", "/business/token/{serviceId}"})
    public Mono<ResponseEntity<Void>> deleteServiceTokenCache(
            @Parameter(description = "服务ID") @PathVariable String serviceId
    ) {
        return ResponseFlux.noContent(gatewayCacheService.removeServiceTokenCache(serviceId));
    }

    @Operation(summary = "初始化Filter缓存信息", description = "初始化区划存信息到Filter")
    @PostMapping("/init/filter")
    public Mono<ResponseEntity<Void>> initFilterCache() {
        return ResponseFlux.noContent(gatewayCacheService.addFilterCache());
    }

    @Operation(summary = "更新权限缓存", description = "更新权限缓存")
    @GetMapping("/reload/res/auth")
    public Mono<ResponseEntity<Void>> reloadResAuth() {
        return ResponseFlux.noContent(resourceRoleService.addUrlAndRoleToRedis());
    }
}
