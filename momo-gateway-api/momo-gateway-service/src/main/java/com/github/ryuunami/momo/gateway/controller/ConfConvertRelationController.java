package com.github.ryuunami.momo.gateway.controller;

import com.github.ryuunami.momo.common.utils.ResponseFlux;
import com.github.ryuunami.momo.common.utils.ResultObj;
import com.github.ryuunami.momo.gateway.service.ConfConvertRelationService;
import com.github.ryuunami.momo.gateway.vo.ConvertRelationVo;
import com.github.ryuunami.momo.gateway.vo.search.ConvertRelationPageSearch;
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
 * 转换关联控制器
 *
 * @author ryuunami
 */
@RestController
@RequestMapping("/gateway/conf/convert")
@Slf4j
@RequiredArgsConstructor
public class ConfConvertRelationController {

    private final ConfConvertRelationService confConvertRelationService;

    @Operation(summary = "根据id取得转换关联信息", description = "根据id取得转换关联信息")
    @GetMapping("/relation/{id}")
    public Mono<ResponseEntity<ResultObj<ConvertRelationVo>>> findByConvertRelationId(
            @Parameter(description = "转换关联信息ID") @PathVariable String id) {
        return ResponseFlux.ok(confConvertRelationService.findConvertRelationById(id));
    }

    @Operation(summary = "转换关联信息分页列表查询", description = "转换关联信息分页列表查询")
    @GetMapping("/relation/pages")
    public Mono<ResponseEntity<PagedModel<ConvertRelationVo>>> convertRelationPage(
            @Parameter(description = "转换关联信息查询参数") ConvertRelationPageSearch search) {
        return ResponseFlux.okPage(confConvertRelationService.findConvertRelationAndPager(search));
    }

    @Operation(summary = "新增转换关联信息", description = "新增转换关联信息")
    @PostMapping("/relation/add")
    public Mono<ResponseEntity<ResultObj<ConvertRelationVo>>> addConvertRelation(
            @Parameter(description = "转换关联信息") @Validated @RequestBody ConvertRelationVo convertRelationVo) {
        return confConvertRelationService.addConvertRelation(convertRelationVo).flatMap(convert -> {
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(UriComponentsBuilder.newInstance().path("/gateway/conf/convert/relation/{id}")
                    .buildAndExpand(convert.getConvertRelationId()).toUri());
            return ResponseFlux.created(Mono.just(convert), headers);
        });
    }

    @Operation(summary = "保存转换关联信息", description = "保存转换关联信息")
    @PutMapping("/relation/{id}")
    public Mono<ResponseEntity<Void>> updateConvertRelation(
            @Parameter(description = "转换关联信息ID") @PathVariable String id,
            @Parameter(description = "转换关联信息") @Validated @RequestBody ConvertRelationVo convertRelationVo) {
        convertRelationVo.setConvertRelationId(id);
        return ResponseFlux.noContent(confConvertRelationService.saveConvertRelation(convertRelationVo));
    }

    @Operation(summary = "删除转换关联信息", description = "删除转换关联信息")
    @DeleteMapping("/relation/{id}")
    public Mono<ResponseEntity<Void>> deleteConvertRelation(
            @Parameter(description = "转换关联信息ID") @PathVariable String id) {
        return ResponseFlux.noContent(confConvertRelationService.deleteConvertRelation(id));
    }

    @Operation(summary = "修改转换关联状态", description = "修改转换关联状态")
    @PutMapping("/relation/{id}/{enable}")
    public Mono<ResponseEntity<Void>> changeConvertRelationEnable(
            @Parameter(description = "转换关联信息ID") @PathVariable String id,
            @Parameter(description = "是否启用") @PathVariable String enable) {
        return ResponseFlux.noContent(confConvertRelationService.updateConvertRelationEnable(id, enable));
    }
}
