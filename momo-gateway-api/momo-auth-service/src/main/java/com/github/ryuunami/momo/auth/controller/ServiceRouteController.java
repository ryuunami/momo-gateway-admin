package com.github.ryuunami.momo.auth.controller;

import com.github.ryuunami.momo.auth.service.ServiceRouteService;
import com.github.ryuunami.momo.model.utils.ResponseInfo;
import com.github.ryuunami.momo.model.utils.ResultObj;
import com.github.ryuunami.momo.model.utils.ResultSet;
import com.github.ryuunami.momo.model.vo.ServiceRouteVo;
import com.github.ryuunami.momo.model.vo.search.ServiceRoutePageSearch;
import com.github.ryuunami.momo.model.vo.search.ServiceRouteSearch;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

/**
 * 服务路由管理控制器
 *
 * @author ryuunami
 */
@RestController
@RequestMapping("/api/service/route")
@Tag(name = "服务路由管理Api")
@RequiredArgsConstructor
@Slf4j
public class ServiceRouteController {

    private final ServiceRouteService serviceRouteService;

    @Operation(summary = "根据id查找服务路由", description = "根据id查找服务路由")
    @GetMapping("/{id}")
    public ResponseEntity<ResultObj<ServiceRouteVo>> findServiceRouteById(
            @Parameter(description = "服务路由id") @PathVariable String id) {
        return ResponseInfo.ok(serviceRouteService.getServiceRouteById(id));
    }

    @Operation(summary = "服务路由查询分页列表", description = "服务路由查询分页列表")
    @GetMapping("/page")
    public ResponseEntity<PagedModel<ServiceRouteVo>> serviceRoutePage(
            @Parameter(description = "服务路由分页查询条件") @Validated ServiceRoutePageSearch search) {
        PagedModel<ServiceRouteVo> serviceRoutePage = serviceRouteService.getServiceRoutePage(search);
        return ResponseInfo.ok(serviceRoutePage);
    }

    @Operation(summary = "查询服务路由列表", description = "查询服务路由列表")
    @GetMapping("/list")
    public ResponseEntity<ResultSet<ServiceRouteVo>> serviceRouteList(
            @Parameter(description = "服务路由查询条件") @Validated ServiceRouteSearch search) {
        List<ServiceRouteVo> serviceRoutes = serviceRouteService.getServiceRoutes(search);
        return ResponseInfo.ok(serviceRoutes);
    }

    @Operation(summary = "增加服务路由", description = "增加服务路由")
    @PostMapping
    public ResponseEntity<ResultObj<ServiceRouteVo>> add(
            @Parameter(description = "服务路由信息") @Validated @RequestBody ServiceRouteVo vo) {
        HttpHeaders headers = new HttpHeaders();
        ServiceRouteVo route = serviceRouteService.addServiceRoute(vo);
        headers.setLocation(UriComponentsBuilder.newInstance().path("/api/service/route/{id}")
                .buildAndExpand(route.getServiceRouteId()).toUri());
        return ResponseInfo.created(route, headers);
    }

    @Operation(summary = "保存服务路由", description = "保存服务路由")
    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @Parameter(description = "服务路由id") @PathVariable String id,
            @Parameter(description = "服务路由信息") @Validated @RequestBody ServiceRouteVo vo) {
        vo.setServiceRouteId(id);
        serviceRouteService.saveServiceRoute(vo);
        return ResponseInfo.noContent();
    }

    @Operation(summary = "删除服务路由", description = "删除服务路由")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteServiceRoute(
            @Parameter(description = "服务路由id") @PathVariable String id) {
        serviceRouteService.deleteServiceRoute(id);
        return ResponseInfo.noContent();
    }
}
