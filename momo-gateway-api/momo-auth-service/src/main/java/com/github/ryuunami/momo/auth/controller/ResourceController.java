package com.github.ryuunami.momo.auth.controller;

import com.github.ryuunami.momo.auth.service.ResourceService;
import com.github.ryuunami.momo.common.utils.ResponseInfo;
import com.github.ryuunami.momo.common.utils.ResultObj;
import com.github.ryuunami.momo.common.utils.ResultSet;
import com.github.ryuunami.momo.model.vo.ResourceVo;
import com.github.ryuunami.momo.model.vo.TreeListVo;
import com.github.ryuunami.momo.model.vo.search.ResourcePageSearch;
import com.github.ryuunami.momo.model.vo.search.ResourceSearch;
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
 * 资源控制器
 *
 * @author ryuunami
 */
@RestController
@RequestMapping("/api/resource")
@Tag(name = "资源管理Api")
@RequiredArgsConstructor
@Slf4j
public class ResourceController {

    private final ResourceService resourceService;

    @Operation(summary = "根据id查找资源", description = "根据id查找资源")
    @GetMapping("/{id}")
    public ResponseEntity<ResultObj<ResourceVo>> findResourceById(
            @Parameter(description = "资源id") @PathVariable String id) {
        return ResponseInfo.ok(resourceService.getResourceById(id));
    }

    @Operation(summary = "资源查询分页列表", description = "资源查询分页列表")
    @GetMapping("/page")
    public ResponseEntity<PagedModel<ResourceVo>> resourcePage(
            @Parameter(description = "资源分页查询条件") @Validated ResourcePageSearch search) {
        PagedModel<ResourceVo> resourcePage = resourceService.getResourcePage(search);
        return ResponseInfo.ok(resourcePage);
    }

    @Operation(summary = "查询资源列表", description = "查询资源列表")
    @GetMapping("/list")
    public ResponseEntity<ResultSet<ResourceVo>> resourceList(
            @Parameter(description = "资源查询条件") @Validated ResourceSearch search) {
        List<ResourceVo> resources = resourceService.getResources(search);
        return ResponseInfo.ok(resources);
    }

    @Operation(summary = "查询资源树", description = "根据客户端ID查询资源树形结构")
    @GetMapping("/tree")
    public ResponseEntity<ResultSet<TreeListVo>> resourceTree(
            @Parameter(description = "客户端id（可选）") @RequestParam(required = false) String clientId) {
        List<TreeListVo> treeList = resourceService.getResourceTree(clientId);
        return ResponseInfo.ok(treeList);
    }

    @Operation(summary = "增加资源", description = "增加资源")
    @PostMapping
    public ResponseEntity<ResultObj<ResourceVo>> add(
            @Parameter(description = "资源信息") @Validated @RequestBody ResourceVo vo) {
        HttpHeaders headers = new HttpHeaders();
        ResourceVo resource = resourceService.addResource(vo);
        headers.setLocation(UriComponentsBuilder.newInstance().path("/api/resource/{id}")
                .buildAndExpand(resource.getResourceId()).toUri());
        return ResponseInfo.created(resource, headers);
    }

    @Operation(summary = "保存资源", description = "保存资源")
    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @Parameter(description = "资源id") @PathVariable String id,
            @Parameter(description = "资源信息") @Validated @RequestBody ResourceVo vo) {
        vo.setResourceId(id);
        resourceService.saveResource(vo);
        return ResponseInfo.noContent();
    }

    @Operation(summary = "删除资源", description = "删除资源")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResource(
            @Parameter(description = "资源id") @PathVariable String id) {
        resourceService.deleteResource(id);
        return ResponseInfo.noContent();
    }
}
