package com.github.ryuunami.momo.task.controller;

import com.github.ryuunami.momo.common.utils.ResponseInfo;
import com.github.ryuunami.momo.common.utils.ResultObj;
import com.github.ryuunami.momo.common.utils.ResultSet;
import com.github.ryuunami.momo.task.service.ScheduledEtlDbService;
import com.github.ryuunami.momo.task.vo.ScheduledEtlDbVo;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlDbPageSearch;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlDbSearch;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 数据转换用数据库管理控制器
 */
@RestController
@RequestMapping("/api/db")
@Tag(name = "数据转换用数据库管理控制类")
@Slf4j
@RequiredArgsConstructor
public class ScheduledEtlDbController {

    private final ScheduledEtlDbService scheduledEtlDbService;

    @Operation(summary = "根据id取得转换用数据库", description = "根据id取得转换用数据库")
    @GetMapping("/{id}")
    public ResponseEntity<ResultObj<ScheduledEtlDbVo>> findScheduledEtlDbById(
            @Parameter(description = "转换用数据库id") @PathVariable String id) {
        return ResponseInfo.ok(scheduledEtlDbService.getScheduledEtlDbById(id));
    }

    @Operation(summary = "取得转换用数据库精简选项列表", description = "仅返回数据库id与展示名称，用于下拉选择")
    @GetMapping("/all")
    public ResponseEntity<ResultSet<ScheduledEtlDbVo>> findScheduledEtlDbAll() {
        List<ScheduledEtlDbVo> list = scheduledEtlDbService.getScheduledEtlDbOptions();
        return ResponseInfo.ok(list);
    }

    @Operation(summary = "查询转换用数据库列表", description = "根据条件查询转换用数据库列表")
    @GetMapping("/list")
    public ResponseEntity<ResultSet<ScheduledEtlDbVo>> findScheduledEtlDbList(
            @Parameter(description = "转换用数据库查询条件") @Validated ScheduledEtlDbSearch search) {
        List<ScheduledEtlDbVo> list = scheduledEtlDbService.getScheduledEtlDbs(search);
        return ResponseInfo.ok(list);
    }

    @Operation(summary = "取得转换用数据库分页数据", description = "取得转换用数据库分页数据")
    @GetMapping("/page")
    public ResponseEntity<PagedModel<ScheduledEtlDbVo>> findScheduledEtlDbPage(
            @Parameter(description = "转换用数据库分页查询条件") @Validated ScheduledEtlDbPageSearch search) {
        PagedModel<ScheduledEtlDbVo> page = scheduledEtlDbService.getScheduledEtlDbPage(search);
        return ResponseInfo.ok(page);
    }

    @Operation(summary = "新增转换用数据库", description = "新增转换用数据库")
    @PostMapping
    public ResponseEntity<ResultObj<ScheduledEtlDbVo>> addScheduledEtlDb(
            @Parameter(description = "转换用数据库") @Validated @RequestBody ScheduledEtlDbVo vo) {
        ScheduledEtlDbVo created = scheduledEtlDbService.addScheduledEtlDb(vo);
        return ResponseInfo.created(created, "/api/db/{id}", created.getConvertDbId());
    }

    @Operation(summary = "更新转换用数据库", description = "更新转换用数据库")
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateScheduledEtlDb(
            @Parameter(description = "转换用数据库id") @PathVariable String id,
            @Parameter(description = "转换用数据库") @Validated @RequestBody ScheduledEtlDbVo vo) {
        vo.setConvertDbId(id);
        scheduledEtlDbService.saveScheduledEtlDb(vo);
        return ResponseInfo.noContent();
    }

    @Operation(summary = "删除转换用数据库", description = "删除转换用数据库")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteScheduledEtlDb(
            @Parameter(description = "转换用数据库id") @PathVariable String id) {
        scheduledEtlDbService.deleteScheduledEtlDb(id);
        return ResponseInfo.noContent();
    }

}
