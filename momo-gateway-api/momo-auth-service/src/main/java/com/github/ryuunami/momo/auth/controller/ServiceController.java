package com.github.ryuunami.momo.auth.controller;

import com.github.ryuunami.momo.auth.service.ServiceService;
import com.github.ryuunami.momo.model.utils.ResponseInfo;
import com.github.ryuunami.momo.model.utils.ResultObj;
import com.github.ryuunami.momo.model.utils.ResultSet;
import com.github.ryuunami.momo.model.vo.ServiceVo;
import com.github.ryuunami.momo.model.vo.search.ServicePageSearch;
import com.github.ryuunami.momo.model.vo.search.ServiceSearch;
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
 * 服务管理控制器
 *
 * @author ryuunami
 */
@RestController
@RequestMapping("/api/service")
@Tag(name = "服务管理Api")
@RequiredArgsConstructor
@Slf4j
public class ServiceController {

    private final ServiceService serviceService;

    @Operation(summary = "根据id查找服务", description = "根据id查找服务")
    @GetMapping("/{id}")
    public ResponseEntity<ResultObj<ServiceVo>> findServiceById(
            @Parameter(description = "服务id") @PathVariable String id) {
        return ResponseInfo.ok(serviceService.getServiceById(id));
    }

    @Operation(summary = "服务查询分页列表", description = "服务查询分页列表")
    @GetMapping("/page")
    public ResponseEntity<PagedModel<ServiceVo>> servicePage(
            @Parameter(description = "服务分页查询条件") @Validated ServicePageSearch search) {
        PagedModel<ServiceVo> servicePage = serviceService.getServicePage(search);
        return ResponseInfo.ok(servicePage);
    }

    @Operation(summary = "查询服务列表", description = "查询服务列表")
    @GetMapping("/list")
    public ResponseEntity<ResultSet<ServiceVo>> serviceList(
            @Parameter(description = "服务查询条件") @Validated ServiceSearch search) {
        List<ServiceVo> services = serviceService.getServices(search);
        return ResponseInfo.ok(services);
    }

    @Operation(summary = "增加服务", description = "增加服务")
    @PostMapping
    public ResponseEntity<ResultObj<ServiceVo>> add(
            @Parameter(description = "服务信息") @Validated @RequestBody ServiceVo vo) {
        HttpHeaders headers = new HttpHeaders();
        ServiceVo service = serviceService.addService(vo);
        headers.setLocation(UriComponentsBuilder.newInstance().path("/api/service/{id}")
                .buildAndExpand(service.getServiceId()).toUri());
        return ResponseInfo.created(service, headers);
    }

    @Operation(summary = "保存服务", description = "保存服务")
    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @Parameter(description = "服务id") @PathVariable String id,
            @Parameter(description = "服务信息") @Validated @RequestBody ServiceVo vo) {
        vo.setServiceId(id);
        serviceService.saveService(vo);
        return ResponseInfo.noContent();
    }

    @Operation(summary = "删除服务", description = "删除服务")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteService(
            @Parameter(description = "服务id") @PathVariable String id) {
        serviceService.deleteService(id);
        return ResponseInfo.noContent();
    }
}
