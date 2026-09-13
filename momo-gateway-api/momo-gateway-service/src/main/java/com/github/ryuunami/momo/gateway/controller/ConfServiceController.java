package com.github.ryuunami.momo.gateway.controller;

import com.github.ryuunami.momo.common.utils.ResponseFlux;
import com.github.ryuunami.momo.common.utils.ResultObj;
import com.github.ryuunami.momo.common.utils.ResultSet;
import com.github.ryuunami.momo.gateway.service.ConfServiceService;
import com.github.ryuunami.momo.gateway.vo.PermissionTokenVo;
import com.github.ryuunami.momo.gateway.vo.ServiceVo;
import com.github.ryuunami.momo.gateway.vo.search.ServicePageSearch;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

/**
 * 业务服务管理相关控制器
 *
 * @author ryuunami
 */
@RestController
@RequestMapping("/gateway/conf/service")
@Slf4j
@RequiredArgsConstructor
public class ConfServiceController {

    private final ConfServiceService confServiceService;

    @Operation(summary = "根据id取得业务服务", description = "根据id取得业务服务")
    @GetMapping("/{id}")
    public Mono<ResponseEntity<ResultObj<ServiceVo>>> findByServiceId(
            @Parameter(description = "业务服务ID") @PathVariable String id) {
        return ResponseFlux.ok(confServiceService.findServiceById(id));
    }


    @Operation(summary = "业务服务分页列表查询", description = "业务服务分页列表查询")
    @GetMapping("/pages")
    public Mono<ResponseEntity<PagedModel<ServiceVo>>> pageService(
            @Parameter(description = "业务服务ID") ServicePageSearch search) {
        return ResponseFlux.okPage(confServiceService.findServiceAndPager(search));
    }

    @Operation(summary = "业务服务列表查询", description = "业务服务列表查询")
    @GetMapping("/list")
    public Mono<ResponseEntity<ResultSet<ServiceVo>>> businessAll() {
        return ResponseFlux.okList(confServiceService.findServiceAll("1"));
    }

    @Operation(summary = "新增业务服务", description = "新增业务服务")
    @PostMapping("/add")
    public Mono<ResponseEntity<ResultObj<ServiceVo>>> addService(
            @Parameter(description = "业务服务信息") @Validated @RequestBody ServiceVo business) {
        return confServiceService.addService(business).flatMap(bs -> {
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(UriComponentsBuilder.newInstance().path("/gateway/conf/service/{id}")
                    .buildAndExpand(bs.getServiceId()).toUri());
            return ResponseFlux.created(Mono.just(bs), headers);
        });
    }

    @Operation(summary = "保存业务服务", description = "保存业务服务")
    @PutMapping("/{id}")
    public Mono<ResponseEntity<Void>> updateService(
            @Parameter(description = "业务服务ID") @PathVariable String id,
            @Parameter(description = "业务服务信息") @Validated @RequestBody ServiceVo business) {
        business.setServiceId(id);
        return ResponseFlux.noContent(confServiceService.saveService(business));
    }

    @Operation(summary = "删除业务服务", description = "删除业务服务")
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteService(
            @Parameter(description = "业务服务ID") @PathVariable String id) {
        return ResponseFlux.noContent(confServiceService.deleteService(id));
    }

    @Operation(summary = "修改业务服务状态", description = "修改业务服务状态")
    @PutMapping("/{id}/{enable}")
    public Mono<ResponseEntity<Void>> changeServiceEnable(
            @Parameter(description = "业务服务ID") @PathVariable String id,
            @Parameter(description = "是否启用") @PathVariable String enable) {
        return ResponseFlux.noContent(confServiceService.updateServiceEnable(id, enable));
    }


    @Operation(summary = "业务服务令牌查询", description = "业务服务令牌查询")
    @GetMapping("/token/bs/{businessId}")
    public Mono<ResponseEntity<ResultObj<PermissionTokenVo>>> findTokenByServiceId(
            @Parameter(description = "业务服务ID") @PathVariable String businessId) {
        return ResponseFlux.ok(confServiceService.findTokenByServiceId(businessId));
    }

    @Operation(summary = "业务服务根据令牌ID查询令牌信息", description = "业务服务根据令牌ID查询令牌信息")
    @GetMapping("/token/{id}")
    public Mono<ResponseEntity<ResultObj<PermissionTokenVo>>> findTokenById(
            @Parameter(description = "业务服务令牌ID") @PathVariable String id) {
        return ResponseFlux.ok(confServiceService.findTokenByPermissionTokenId(id));
    }

    @Operation(summary = "新增业务服务令牌信息", description = "新增业务服务令牌信息")
    @PostMapping("/token/add")
    public Mono<ResponseEntity<ResultObj<PermissionTokenVo>>> addExchangeToken(
            @Parameter(description = "业务服务令牌信息") @Validated @RequestBody PermissionTokenVo permissionToken) {
        return confServiceService.addToken(permissionToken).flatMap(tk -> {
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(UriComponentsBuilder.newInstance().path("/gateway/conf/service/token/{id}")
                    .buildAndExpand(tk.getPermissionTokenId()).toUri());
            return ResponseFlux.created(Mono.just(tk), headers);
        });
    }

    @Operation(summary = "保存业务服务令牌信息", description = "保存业务服务令牌信息")
    @PutMapping("/token/{id}")
    public Mono<ResponseEntity<Void>> updateExchangeToken(
            @Parameter(description = "业务服务令牌信息ID") @PathVariable String id,
            @Parameter(description = "业务服务令牌信息") @Validated @RequestBody PermissionTokenVo tokenVo) {
        tokenVo.setPermissionTokenId(id);
        return ResponseFlux.noContent(confServiceService.saveToken(tokenVo));
    }

    @Operation(summary = "删除业务服务令牌信息", description = "删除业务服务令牌信息")
    @DeleteMapping("/token/{id}")
    public Mono<ResponseEntity<Void>> deleteExchangeToken(
            @Parameter(description = "业务服务令牌信息ID") @PathVariable String id) {
        return ResponseFlux.noContent(confServiceService.deleteToken(id));
    }

}
