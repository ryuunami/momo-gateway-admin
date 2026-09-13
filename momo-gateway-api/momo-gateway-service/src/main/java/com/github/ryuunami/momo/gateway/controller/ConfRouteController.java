package com.github.ryuunami.momo.gateway.controller;

import com.github.ryuunami.momo.common.utils.ResponseFlux;
import com.github.ryuunami.momo.common.utils.ResultObj;
import com.github.ryuunami.momo.common.utils.ResultSet;
import com.github.ryuunami.momo.gateway.service.ConfRouteService;
import com.github.ryuunami.momo.gateway.service.ConfServiceService;
import com.github.ryuunami.momo.gateway.vo.*;
import com.github.ryuunami.momo.gateway.vo.search.ServiceRoutePageSearch;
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
 * 业务服务接口管理相关控制器
 *
 * @author ryuunami
 */
@RestController
@RequestMapping("/gateway/conf/route")
@Slf4j
@RequiredArgsConstructor
public class ConfRouteController {

    private final ConfRouteService confRouteService;
    private final ConfServiceService confServiceService;

    @Operation(summary = "根据id取得接口信息", description = "根据id取得接口信息")
    @GetMapping("/{id}")
    public Mono<ResponseEntity<ResultObj<ServiceRouteVo>>> findServiceRouteById(
            @Parameter(description = "业务系统接口ID") @PathVariable String id) {
        return ResponseFlux.ok(confRouteService.findServiceRouteById(id));
    }

    @Operation(summary = "根据id取得接口信息，增加业务系统一些信息", description = "根据id取得接口信息，增加业务系统一些信息")
    @GetMapping("/{id}/business")
    public Mono<ResponseEntity<ResultObj<ServiceRouteVo>>> findServiceRouteByIdAddService(
            @Parameter(description = "业务系统接口ID") @PathVariable String id) {
        return ResponseFlux.ok(confRouteService.findServiceRouteById(id)
                .flatMap(it -> confServiceService.findServiceById(it.getServiceId())
                        .map(bs -> {
                            it.setServiceName(bs.getServiceName());
                            it.setBaseUrl(bs.getBaseUrl());
                            return it;
                        })));
    }

    @Operation(summary = "接口分页列表查询", description = "接口分页列表查询")
    @GetMapping("/pages")
    public Mono<ResponseEntity<PagedModel<ServiceRouteVo>>> findServiceRouteAndPager(
            @Parameter(description = "接口ID") ServiceRoutePageSearch search) {
        return ResponseFlux.okPage(confRouteService.findServiceRouteAndPager(search));
    }

    @Operation(summary = "根据业务系统ID查询接口", description = "根据业务系统ID查询接口")
    @GetMapping("/business/{businessId}")
    public Mono<ResponseEntity<ResultSet<ServiceRouteVo>>> findByServiceId(
            @Parameter(description = "业务系统ID") @PathVariable String businessId) {
        return ResponseFlux.okList(confRouteService.findServiceRouteByServiceId(businessId));
    }

    @Operation(summary = "新增接口", description = "新增接口")
    @PostMapping("/add")
    public Mono<ResponseEntity<ResultObj<ServiceRouteVo>>> addServiceRoute(
            @Parameter(description = "接口信息") @Validated @RequestBody ServiceRouteVo businessRoute) {
        return confRouteService.addServiceRoute(businessRoute).flatMap(bs -> {
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(UriComponentsBuilder.newInstance().path("/gateway/conf/route/{id}")
                    .buildAndExpand(bs.getServiceRouteId()).toUri());
            return ResponseFlux.created(Mono.just(bs), headers);
        });
    }

    @Operation(summary = "保存接口", description = "保存接口")
    @PutMapping("/{id}")
    public Mono<ResponseEntity<Void>> updateServiceRoute(
            @Parameter(description = "接口ID") @PathVariable String id,
            @Parameter(description = "接口信息") @Validated @RequestBody ServiceRouteVo businessRoute) {
        businessRoute.setServiceRouteId(id);
        return ResponseFlux.noContent(confRouteService.saveServiceRoute(businessRoute));
    }

    @Operation(summary = "删除接口", description = "删除接口")
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteServiceRoute(
            @Parameter(description = "接口ID") @PathVariable String id) {
        return ResponseFlux.noContent(confRouteService.deleteServiceRoute(id));
    }

    @Operation(summary = "修改业务系统接口状态", description = "修改业务系统接口状态")
    @PutMapping("/{id}/{enable}")
    public Mono<ResponseEntity<Void>> changeServiceRouteEnable(
            @Parameter(description = "接口ID") @PathVariable String id,
            @Parameter(description = "是否启用") @PathVariable String enable) {
        return ResponseFlux.noContent(confRouteService.updateServiceRouteEnable(id, enable));
    }

    @Operation(summary = "根据id取得接口请求头信息", description = "根据id取得接口请求头信息")
    @GetMapping("/header/{id}")
    public Mono<ResponseEntity<ResultObj<ServiceRouteHeaderVo>>> findServiceRouteHeaderById(
            @Parameter(description = "请求头ID") @PathVariable String id) {
        return ResponseFlux.ok(confRouteService.findHeaderById(id));
    }

    @Operation(summary = "接口请求头信息查询", description = "接口请求头信息查询")
    @GetMapping("/header/interface/{businessRouteId}")
    public Mono<ResponseEntity<ResultSet<ServiceRouteHeaderVo>>> findServiceRouteHeaders(
            @Parameter(description = "接口ID") @PathVariable String businessRouteId) {
        return ResponseFlux.okList(confRouteService.findHeaderByServiceRouteId(businessRouteId));
    }

    @Operation(summary = "新增接口请求头信息", description = "新增接口请求头信息")
    @PostMapping("/header/add")
    public Mono<ResponseEntity<ResultObj<ServiceRouteHeaderVo>>> addServiceRouteHeader(
            @Parameter(description = "接口信息") @Validated @RequestBody ServiceRouteHeaderVo headerVo) {
        return confRouteService.addHeader(headerVo).flatMap(bs -> {
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(UriComponentsBuilder.newInstance().path("/gateway/conf/route/header/{id}")
                    .buildAndExpand(bs.getServiceRouteHeaderId()).toUri());
            return ResponseFlux.created(Mono.just(bs), headers);
        });
    }

    @Operation(summary = "保存接口请求头信息", description = "保存接口请求头信息")
    @PutMapping("/header/{id}")
    public Mono<ResponseEntity<Void>> updateServiceHeaderRoute(
            @Parameter(description = "接口请求头ID") @PathVariable String id,
            @Parameter(description = "接口请求头信息") @Validated @RequestBody ServiceRouteHeaderVo headerVo) {
        headerVo.setServiceRouteHeaderId(id);
        return ResponseFlux.noContent(confRouteService.saveHeader(headerVo));
    }

    @Operation(summary = "删除接口请求头信息", description = "删除接口请求头信息")
    @DeleteMapping("/header/{id}")
    public Mono<ResponseEntity<Void>> deleteServiceHeaderRoute(
            @Parameter(description = "接口请求头ID") @PathVariable String id) {
        return ResponseFlux.noContent(confRouteService.deleteHeader(id));
    }

    @Operation(summary = "根据id取得接口请求路径信息", description = "根据id取得接口请求路径信息")
    @GetMapping("/path/{id}")
    public Mono<ResponseEntity<ResultObj<ServiceRoutePathVo>>> findServiceRoutePathById(
            @Parameter(description = "请求头ID") @PathVariable String id) {
        return ResponseFlux.ok(confRouteService.findPathById(id));
    }

    @Operation(summary = "接口请求路径信息查询", description = "接口请求路径信息查询")
    @GetMapping("/path/interface/{businessRouteId}")
    public Mono<ResponseEntity<ResultSet<ServiceRoutePathVo>>> findServiceRoutePaths(
            @Parameter(description = "接口ID") @PathVariable String businessRouteId) {
        return ResponseFlux.okList(confRouteService.findPathByServiceRouteId(businessRouteId));
    }

    @Operation(summary = "新增接口请求路径信息", description = "新增接口请求路径信息")
    @PostMapping("/path/add")
    public Mono<ResponseEntity<ResultObj<ServiceRoutePathVo>>> addServiceRoutePath(
            @Parameter(description = "接口路径信息") @Validated @RequestBody ServiceRoutePathVo pathVo) {
        return confRouteService.addPath(pathVo).flatMap(path -> {
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(UriComponentsBuilder.newInstance().path("/gateway/conf/route/path/{id}")
                    .buildAndExpand(path.getServiceRoutePathId()).toUri());
            return ResponseFlux.created(Mono.just(path), headers);
        });
    }

    @Operation(summary = "保存接口请求路径信息", description = "保存接口请求路径信息")
    @PutMapping("/path/{id}")
    public Mono<ResponseEntity<Void>> updateServicePathRoute(
            @Parameter(description = "接口请求路径ID") @PathVariable String id,
            @Parameter(description = "接口请求路径信息") @Validated @RequestBody ServiceRoutePathVo pathVo) {
        pathVo.setServiceRoutePathId(id);
        return ResponseFlux.noContent(confRouteService.savePath(pathVo));
    }

    @Operation(summary = "删除接口请求路径信息", description = "删除接口请求路径信息")
    @DeleteMapping("/path/{id}")
    public Mono<ResponseEntity<Void>> deleteServicePathRoute(
            @Parameter(description = "接口请求路径ID") @PathVariable String id) {
        return ResponseFlux.noContent(confRouteService.deletePath(id));
    }

    @Operation(summary = "根据id取得接口请求参数信息", description = "根据id取得接口请求参数信息")
    @GetMapping("/param/{id}")
    public Mono<ResponseEntity<ResultObj<ServiceRouteParamVo>>> findServiceRouteParamById(
            @Parameter(description = "请求参数ID") @PathVariable String id) {
        return ResponseFlux.ok(confRouteService.findParamById(id));
    }

    @Operation(summary = "接口请求参数信息查询", description = "接口请求参数信息查询")
    @GetMapping("/param/interface/{businessRouteId}")
    public Mono<ResponseEntity<ResultSet<ServiceRouteParamVo>>> findServiceRouteParams(
            @Parameter(description = "接口ID") @PathVariable String businessRouteId) {
        return ResponseFlux.okList(confRouteService.findParamByServiceRouteId(businessRouteId));
    }

    @Operation(summary = "新增接口请求参数信息", description = "新增接口请求参数信息")
    @PostMapping("/param/add")
    public Mono<ResponseEntity<ResultObj<ServiceRouteParamVo>>> addServiceRouteParam(
            @Parameter(description = "接口信息") @Validated @RequestBody ServiceRouteParamVo paramVo) {
        return confRouteService.addParam(paramVo).flatMap(bs -> {
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(UriComponentsBuilder.newInstance().path("/gateway/conf/route/param/{id}")
                    .buildAndExpand(bs.getServiceRouteParamId()).toUri());
            return ResponseFlux.created(Mono.just(bs), headers);
        });
    }

    @Operation(summary = "保存接口请求参数信息", description = "保存接口请求参数信息")
    @PutMapping("/param/{id}")
    public Mono<ResponseEntity<Void>> updateServiceParamRoute(
            @Parameter(description = "接口请求参数ID") @PathVariable String id,
            @Parameter(description = "接口请求参数信息") @Validated @RequestBody ServiceRouteParamVo paramVo) {
        paramVo.setServiceRouteParamId(id);
        return ResponseFlux.noContent(confRouteService.saveParam(paramVo));
    }

    @Operation(summary = "删除接口请求参数信息", description = "删除接口请求参数信息")
    @DeleteMapping("/param/{id}")
    public Mono<ResponseEntity<Void>> deleteServiceParamRoute(
            @Parameter(description = "接口请求参数ID") @PathVariable String id) {
        return ResponseFlux.noContent(confRouteService.deleteParam(id));
    }

    @Operation(summary = "根据id取得接口请求体信息", description = "根据id取得接口请求体信息")
    @GetMapping("/request/{id}")
    public Mono<ResponseEntity<ResultObj<ServiceRouteRequestVo>>> findServiceRouteRequestById(
            @Parameter(description = "请求体ID") @PathVariable String id) {
        return ResponseFlux.ok(confRouteService.findRequestById(id));
    }

    @Operation(summary = "接口请求体信息查询", description = "接口请求体信息查询")
    @GetMapping("/request/interface/{businessRouteId}")
    public Mono<ResponseEntity<ResultSet<ServiceRouteRequestVo>>> findServiceRouteRequests(
            @Parameter(description = "接口ID") @PathVariable String businessRouteId) {
        return ResponseFlux.okList(confRouteService.findRequestByServiceRouteId(businessRouteId));
    }

    @Operation(summary = "新增接口请求体信息", description = "新增接口请求体信息")
    @PostMapping("/request/add")
    public Mono<ResponseEntity<ResultObj<ServiceRouteRequestVo>>> addServiceRouteRequest(
            @Parameter(description = "接口信息") @Validated @RequestBody ServiceRouteRequestVo requestVo) {
        return confRouteService.addRequest(requestVo).flatMap(bs -> {
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(UriComponentsBuilder.newInstance().path("/gateway/conf/route/request/{id}")
                    .buildAndExpand(bs.getServiceRouteRequestId()).toUri());
            return ResponseFlux.created(Mono.just(bs), headers);
        });
    }

    @Operation(summary = "保存接口请求体信息", description = "保存接口请求体信息")
    @PutMapping("/request/{id}")
    public Mono<ResponseEntity<Void>> updateServiceRequestRoute(
            @Parameter(description = "接口请求体ID") @PathVariable String id,
            @Parameter(description = "接口请求体信息") @Validated @RequestBody ServiceRouteRequestVo requestVo) {
        requestVo.setServiceRouteRequestId(id);
        return ResponseFlux.noContent(confRouteService.saveRequest(requestVo));
    }

    @Operation(summary = "删除接口请求体信息", description = "删除接口请求体信息")
    @DeleteMapping("/request/{id}")
    public Mono<ResponseEntity<Void>> deleteServiceRequestRoute(
            @Parameter(description = "接口请求体ID") @PathVariable String id) {
        return ResponseFlux.noContent(confRouteService.deleteRequest(id));
    }

    @Operation(summary = "根据id取得接口响应体信息", description = "根据id取得接口响应体信息")
    @GetMapping("/response/{id}")
    public Mono<ResponseEntity<ResultObj<ServiceRouteResponseVo>>> findServiceRouteResponseById(
            @Parameter(description = "响应体ID") @PathVariable String id) {
        return ResponseFlux.ok(confRouteService.findResponseById(id));
    }

    @Operation(summary = "接口响应体信息查询", description = "接口响应体信息查询")
    @GetMapping("/response/interface/{businessRouteId}")
    public Mono<ResponseEntity<ResultSet<ServiceRouteResponseVo>>> findServiceRouteResponses(
            @Parameter(description = "接口ID") @PathVariable String businessRouteId) {
        return ResponseFlux.okList(confRouteService.findResponseByServiceRouteId(businessRouteId));
    }

    @Operation(summary = "新增接口响应体信息", description = "新增接口响应体信息")
    @PostMapping("/response/add")
    public Mono<ResponseEntity<ResultObj<ServiceRouteResponseVo>>> addServiceRouteResponse(
            @Parameter(description = "接口信息") @Validated @RequestBody ServiceRouteResponseVo responseVo) {
        return confRouteService.addResponse(responseVo).flatMap(bs -> {
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(UriComponentsBuilder.newInstance().path("/gateway/conf/route/response/{id}")
                    .buildAndExpand(bs.getServiceRouteResponseId()).toUri());
            return ResponseFlux.created(Mono.just(bs), headers);
        });
    }

    @Operation(summary = "保存接口响应体信息", description = "保存接口响应体信息")
    @PutMapping("/response/{id}")
    public Mono<ResponseEntity<Void>> updateServiceResponseRoute(
            @Parameter(description = "接口响应体ID") @PathVariable String id,
            @Parameter(description = "接口响应体信息") @Validated @RequestBody ServiceRouteResponseVo responseVo) {
        responseVo.setServiceRouteResponseId(id);
        return ResponseFlux.noContent(confRouteService.saveResponse(responseVo));
    }

    @Operation(summary = "删除接口响应体信息", description = "删除接口响应体信息")
    @DeleteMapping("/response/{id}")
    public Mono<ResponseEntity<Void>> deleteServiceResponseRoute(
            @Parameter(description = "接口响应体ID") @PathVariable String id) {
        return ResponseFlux.noContent(confRouteService.deleteResponse(id));
    }

    @Operation(summary = "根据id取得接口过滤信息", description = "根据id取得接口过滤信息")
    @GetMapping("/filter/{id}")
    public Mono<ResponseEntity<ResultObj<ServiceRouteFilterVo>>> findServiceRouteFilterById(
            @Parameter(description = "过滤ID") @PathVariable String id) {
        return ResponseFlux.ok(confRouteService.findFilterById(id));
    }

    @Operation(summary = "接口过滤信息查询", description = "接口过滤信息查询")
    @GetMapping("/filter/interface/{businessRouteId}")
    public Mono<ResponseEntity<ResultSet<ServiceRouteFilterVo>>> findServiceRouteFilters(
            @Parameter(description = "接口ID") @PathVariable String businessRouteId) {
        return ResponseFlux.okList(confRouteService.findFilterByServiceRouteId(businessRouteId));
    }

    @Operation(summary = "新增接口过滤信息", description = "新增接口过滤信息")
    @PostMapping("/filter/add")
    public Mono<ResponseEntity<ResultObj<ServiceRouteFilterVo>>> addServiceRouteFilter(
            @Parameter(description = "接口信息") @Validated @RequestBody ServiceRouteFilterVo filterVo) {
        return confRouteService.addFilter(filterVo).flatMap(bs -> {
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(UriComponentsBuilder.newInstance().path("/gateway/conf/route/filter/{id}")
                    .buildAndExpand(bs.getServiceRouteFilterId()).toUri());
            return ResponseFlux.created(Mono.just(bs), headers);
        });
    }

    @Operation(summary = "保存接口过滤信息", description = "保存接口过滤信息")
    @PutMapping("/filter/{id}")
    public Mono<ResponseEntity<Void>> updateServiceFilterRoute(
            @Parameter(description = "接口过滤ID") @PathVariable String id,
            @Parameter(description = "接口过滤信息") @Validated @RequestBody ServiceRouteFilterVo filterVo) {
        filterVo.setServiceRouteFilterId(id);
        return ResponseFlux.noContent(confRouteService.saveFilter(filterVo));
    }

    @Operation(summary = "删除接口过滤信息", description = "删除接口过滤信息")
    @DeleteMapping("/filter/{id}")
    public Mono<ResponseEntity<Void>> deleteServiceFilterRoute(
            @Parameter(description = "接口过滤ID") @PathVariable String id) {
        return ResponseFlux.noContent(confRouteService.deleteFilter(id));
    }
}

