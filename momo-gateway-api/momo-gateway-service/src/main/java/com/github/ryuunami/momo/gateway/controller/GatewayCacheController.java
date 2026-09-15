package com.github.ryuunami.momo.gateway.controller;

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
        return gatewayCacheService.addConvertCache()
                .then(Mono.defer(() -> Mono.just(ResponseEntity.noContent().build())));
    }

    @Operation(summary = "删除业务系统令牌缓存", description = "删除业务系统令牌缓存")
    @DeleteMapping("/business/token/{businessId}")
    public Mono<ResponseEntity<?>> deleteBusinessTokenCache(
            @Parameter(description = "业务系统ID") @PathVariable String businessId
    ) {
        return gatewayCacheService.removeServiceTokenCache(businessId)
                .then(Mono.defer(() -> Mono.just(ResponseEntity.noContent().build())));
    }

    @Operation(summary = "初始化Filter缓存信息", description = "初始化区划存信息到Filter")
    @PostMapping("/init/filter")
    public Mono<ResponseEntity<?>> initFilterCache() {
        return gatewayCacheService.addFilterCache()
                .then(Mono.defer(() -> Mono.just(ResponseEntity.noContent().build())));
    }

    @Operation(summary = "更新权限缓存", description = "更新权限缓存")
    @GetMapping("/reload/res/auth")
    public Mono<Void> reloadResAuth() {
        return resourceRoleService.addUrlAndRoleToRedis();
    }
}
