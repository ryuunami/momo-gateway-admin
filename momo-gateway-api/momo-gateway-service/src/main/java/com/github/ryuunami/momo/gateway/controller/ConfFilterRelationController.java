package com.github.ryuunami.momo.gateway.controller;

import com.github.ryuunami.momo.common.utils.ResponseFlux;
import com.github.ryuunami.momo.common.utils.ResultObj;
import com.github.ryuunami.momo.gateway.service.ConfFilterRelationService;
import com.github.ryuunami.momo.gateway.vo.FilterRelationOrgVo;
import com.github.ryuunami.momo.gateway.vo.FilterRelationVo;
import com.github.ryuunami.momo.gateway.vo.search.FilterRelationPageSearch;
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
 * 过滤关联用控制器
 *
 * @author bo.liu
 * @version 1.0
 * @since 2024/1/26 17:03
 */
@RestController
@RequestMapping("/gateway/conf/filter")
@Slf4j
@RequiredArgsConstructor
public class ConfFilterRelationController {

    private final ConfFilterRelationService confFilterRelationService;

    @Operation(summary = "根据id取得过滤关联用信息", description = "根据id取得过滤关联用信息")
    @GetMapping("/relation/{id}")
    public Mono<ResponseEntity<ResultObj<FilterRelationVo>>> findByFilterRelationId(
            @Parameter(description = "过滤关联用信息ID") @PathVariable String id) {
        return ResponseFlux.ok(confFilterRelationService.findFilterRelationById(id));
    }

    @Operation(summary = "过滤关联用信息分页列表查询", description = "过滤关联用信息分页列表查询")
    @GetMapping("/relation/pages")
    public Mono<ResponseEntity<PagedModel<FilterRelationVo>>> filterRelationPage(
            @Parameter(description = "过滤关联用信息ID") FilterRelationPageSearch search) {
        return ResponseFlux.okPage(confFilterRelationService.findFilterRelationAndPager(search));
    }

    @Operation(summary = "新增过滤关联用信息", description = "新增过滤关联用信息")
    @PostMapping("/relation/add")
    public Mono<ResponseEntity<ResultObj<FilterRelationVo>>> addFilterRelation(
            @Parameter(description = "过滤关联用信息信息") @Validated @RequestBody FilterRelationVo userTokenVo) {
        return confFilterRelationService.addFilterRelation(userTokenVo).flatMap(user -> {
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(UriComponentsBuilder.newInstance().path("/gateway/conf/filter/relation/{id}")
                    .buildAndExpand(user.getFilterRelationId()).toUri());
            return ResponseFlux.created(Mono.just(user), headers);
        });
    }

    @Operation(summary = "组织过滤关联用信息", description = "组织过滤关联用信息")
    @PostMapping("/relation/organ")
    public Mono<ResponseEntity<Void>> organFilterRelation(
            @Parameter(description = "过滤关联用信息信息") @Validated @RequestBody FilterRelationOrgVo relations) {
        return ResponseFlux.noContent(confFilterRelationService.updateOrgFilterRelation(relations));
    }

    @Operation(summary = "保存过滤关联用信息", description = "保存过滤关联用信息")
    @PutMapping("/relation/{id}")
    public Mono<ResponseEntity<Void>> updateFilterRelation(
            @Parameter(description = "过滤关联用信息ID") @PathVariable String id,
            @Parameter(description = "过滤关联用信息信息") @Validated @RequestBody FilterRelationVo userTokenVo) {
        userTokenVo.setFilterRelationId(id);
        return ResponseFlux.noContent(confFilterRelationService.saveFilterRelation(userTokenVo));
    }

    @Operation(summary = "删除过滤关联用信息", description = "删除过滤关联用信息")
    @DeleteMapping("/relation/{id}")
    public Mono<ResponseEntity<Void>> deleteFilterRelation(
            @Parameter(description = "过滤关联用信息ID") @PathVariable String id) {
        return ResponseFlux.noContent(confFilterRelationService.deleteFilterRelation(id));
    }

    @Operation(summary = "修改过滤关联状态", description = "修改过滤关联状态")
    @PutMapping("/relation/{id}/{enable}")
    public Mono<ResponseEntity<Void>> changeFilterRelationEnable(
            @Parameter(description = "过滤关联用信息ID") @PathVariable String id,
            @Parameter(description = "是否启用") @PathVariable String enable) {
        return ResponseFlux.noContent(confFilterRelationService.updateFilterRelationEnable(id, enable));
    }
}

