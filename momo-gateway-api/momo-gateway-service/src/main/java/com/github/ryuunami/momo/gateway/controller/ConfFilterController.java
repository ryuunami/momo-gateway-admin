package com.github.ryuunami.momo.gateway.controller;

import com.github.ryuunami.momo.common.utils.ResponseFlux;
import com.github.ryuunami.momo.common.utils.ResultObj;
import com.github.ryuunami.momo.gateway.service.ConfFilterService;
import com.github.ryuunami.momo.gateway.vo.FilterRelationOrgVo;
import com.github.ryuunami.momo.gateway.vo.FilterRelationVo;
import com.github.ryuunami.momo.gateway.vo.FilterVo;
import com.github.ryuunami.momo.gateway.vo.search.FilterPageSearch;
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
import reactor.core.publisher.Mono;

import java.util.List;


/**
 * 过滤配置控制器
 *
 * @author ryuunami
 */
@RestController
@RequestMapping("/gateway/conf/filter")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "过滤配置管理")
public class ConfFilterController {

    private final ConfFilterService confFilterService;

    @Operation(summary = "根据id取得过滤配置信息", description = "根据id取得过滤配置信息（包含关联列表）")
    @GetMapping("/{id}")
    public Mono<ResponseEntity<ResultObj<FilterVo>>> findByFilterId(
            @Parameter(description = "过滤配置ID") @PathVariable String id) {
        return ResponseFlux.ok(confFilterService.findFilterById(id));
    }

    @Operation(summary = "过滤配置信息分页列表查询", description = "过滤配置信息分页列表查询")
    @GetMapping("/pages")
    public Mono<ResponseEntity<PagedModel<FilterVo>>> filterPage(
            @Parameter(description = "过滤配置查询参数") FilterPageSearch search) {
        return ResponseFlux.okPage(confFilterService.findFilterAndPager(search));
    }

    @Operation(summary = "新增过滤配置信息", description = "新增过滤配置信息（包含关联列表）")
    @PostMapping("/add")
    public Mono<ResponseEntity<ResultObj<FilterVo>>> addFilter(
            @Parameter(description = "过滤配置信息") @Validated @RequestBody FilterVo filterVo) {
        return confFilterService.addFilter(filterVo).flatMap(filter -> {
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(UriComponentsBuilder.newInstance().path("/gateway/conf/filter/{id}")
                    .buildAndExpand(filter.getFilterId()).toUri());
            return ResponseFlux.created(Mono.just(filter), headers);
        });
    }

    @Operation(summary = "组织机构过滤关联信息", description = "根据机构批量组织过滤关联信息")
    @PostMapping("/organ")
    public Mono<ResponseEntity<Void>> organFilterRelation(
            @Parameter(description = "机构过滤关联信息") @Validated @RequestBody FilterRelationOrgVo relations) {
        return ResponseFlux.noContent(confFilterService.updateOrgFilterRelation(relations));
    }

    @Operation(summary = "保存过滤配置信息", description = "保存过滤配置信息（包含关联列表）")
    @PutMapping("/{id}")
    public Mono<ResponseEntity<Void>> updateFilter(
            @Parameter(description = "过滤配置ID") @PathVariable String id,
            @Parameter(description = "过滤配置信息") @Validated @RequestBody FilterVo filterVo) {
        filterVo.setFilterId(id);
        return ResponseFlux.noContent(confFilterService.saveFilter(filterVo));
    }

    @Operation(summary = "删除过滤配置信息", description = "删除过滤配置信息（级联删除关联列表）")
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteFilter(
            @Parameter(description = "过滤配置ID") @PathVariable String id) {
        return ResponseFlux.noContent(confFilterService.deleteFilter(id));
    }

    @Operation(summary = "修改过滤配置启用状态", description = "修改过滤配置启用状态")
    @PutMapping("/{id}/{enable}")
    public Mono<ResponseEntity<Void>> changeFilterEnable(
            @Parameter(description = "过滤配置ID") @PathVariable String id,
            @Parameter(description = "是否启用（0：禁用，1：启用）") @PathVariable String enable) {
        return ResponseFlux.noContent(confFilterService.updateFilterEnable(id, enable));
    }

    @Operation(summary = "取得过滤配置的所有关联列表", description = "取得过滤配置的所有关联列表")
    @GetMapping("/{id}/relations")
    public Mono<ResponseEntity<ResultObj<List<FilterRelationVo>>>> listRelations(
            @Parameter(description = "过滤配置ID") @PathVariable String id) {
        return ResponseFlux.ok(confFilterService.findRelationsByFilterId(id));
    }

    @Operation(summary = "新增过滤配置单条关联信息", description = "新增过滤配置单条关联信息")
    @PostMapping("/{id}/relation")
    public Mono<ResponseEntity<ResultObj<FilterRelationVo>>> addFilterRelation(
            @Parameter(description = "过滤配置ID") @PathVariable String id,
            @Parameter(description = "关联信息") @Validated @RequestBody FilterRelationVo relationVo) {
        return confFilterService.addFilterRelation(id, relationVo).flatMap(saved -> {
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(UriComponentsBuilder.newInstance().path("/gateway/conf/filter/relation/{relationId}")
                    .buildAndExpand(saved.getFilterRelationId()).toUri());
            return ResponseFlux.created(Mono.just(saved), headers);
        });
    }

    @Operation(summary = "修改过滤配置单条关联信息", description = "修改过滤配置单条关联信息")
    @PutMapping("/relation/{relationId}")
    public Mono<ResponseEntity<Void>> updateFilterRelation(
            @Parameter(description = "关联信息ID") @PathVariable String relationId,
            @Parameter(description = "关联信息") @Validated @RequestBody FilterRelationVo relationVo) {
        return ResponseFlux.noContent(confFilterService.updateFilterRelation(relationId, relationVo));
    }

    @Operation(summary = "删除过滤配置单条关联信息", description = "删除过滤配置单条关联信息")
    @DeleteMapping("/relation/{relationId}")
    public Mono<ResponseEntity<Void>> deleteFilterRelation(
            @Parameter(description = "关联信息ID") @PathVariable String relationId) {
        return ResponseFlux.noContent(confFilterService.deleteFilterRelation(relationId));
    }

    @Operation(summary = "删除过滤配置的所有关联列表", description = "删除指定过滤配置下的所有关联信息")
    @DeleteMapping("/{id}/relations")
    public Mono<ResponseEntity<Void>> deleteAllFilterRelations(
            @Parameter(description = "过滤配置ID") @PathVariable String id) {
        return ResponseFlux.noContent(confFilterService.deleteAllFilterRelations(id));
    }
}


