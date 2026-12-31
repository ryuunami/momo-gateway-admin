package com.github.ryuunami.momo.task.controller;

import com.github.ryuunami.momo.common.utils.ResponseInfo;
import com.github.ryuunami.momo.common.utils.ResultObj;
import com.github.ryuunami.momo.common.utils.ResultSet;
import com.github.ryuunami.momo.task.service.ScheduledEtlSqlService;
import com.github.ryuunami.momo.task.vo.ScheduledEtlSqlVo;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlSqlPageSearch;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlSqlSearch;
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
 * 数据转换用 SQL 配置控制器
 */
@RestController
@RequestMapping("/api/sql")
@Tag(name = "数据转换用SQL配置控制类")
@Slf4j
@RequiredArgsConstructor
public class ScheduledEtlSqlController {

    private final ScheduledEtlSqlService scheduledEtlSqlService;

    @Operation(summary = "根据id取得转换SQL配置", description = "根据id取得转换SQL配置")
    @GetMapping("/{id}")
    public ResponseEntity<ResultObj<ScheduledEtlSqlVo>> findScheduledEtlSqlById(
            @Parameter(description = "转换SQL配置id") @PathVariable String id) {
        return ResponseInfo.ok(scheduledEtlSqlService.getScheduledEtlSqlById(id));
    }

    @Operation(summary = "查询转换SQL配置列表", description = "根据条件查询转换SQL配置列表")
    @GetMapping("/list")
    public ResponseEntity<ResultSet<ScheduledEtlSqlVo>> findScheduledEtlSqlList(
            @Parameter(description = "转换SQL查询条件") @Validated ScheduledEtlSqlSearch search) {
        List<ScheduledEtlSqlVo> list = scheduledEtlSqlService.getScheduledEtlSqls(search);
        return ResponseInfo.ok(list);
    }

    @Operation(summary = "取得转换SQL配置分页数据", description = "取得转换SQL配置分页数据")
    @GetMapping("/page")
    public ResponseEntity<PagedModel<ScheduledEtlSqlVo>> findScheduledEtlSqlPage(
            @Parameter(description = "转换SQL分页查询条件") @Validated ScheduledEtlSqlPageSearch search) {
        PagedModel<ScheduledEtlSqlVo> page = scheduledEtlSqlService.getScheduledEtlSqlPage(search);
        return ResponseInfo.ok(page);
    }

    @Operation(summary = "新增转换SQL配置", description = "新增转换SQL配置")
    @PostMapping
    public ResponseEntity<ResultObj<ScheduledEtlSqlVo>> addScheduledEtlSql(
            @Parameter(description = "转换SQL配置") @Validated @RequestBody ScheduledEtlSqlVo vo) {
        ScheduledEtlSqlVo created = scheduledEtlSqlService.addScheduledEtlSql(vo);
        return ResponseInfo.created(created, "/api/sql/{id}", created.getConvertSqlId());
    }

    @Operation(summary = "更新转换SQL配置", description = "更新转换SQL配置")
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateScheduledEtlSql(
            @Parameter(description = "转换SQL配置id") @PathVariable String id,
            @Parameter(description = "转换SQL配置") @Validated @RequestBody ScheduledEtlSqlVo vo) {
        vo.setConvertSqlId(id);
        scheduledEtlSqlService.saveScheduledEtlSql(vo);
        return ResponseInfo.noContent();
    }

    @Operation(summary = "删除转换SQL配置", description = "删除转换SQL配置")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteScheduledEtlSql(
            @Parameter(description = "转换SQL配置id") @PathVariable String id) {
        scheduledEtlSqlService.deleteScheduledEtlSql(id);
        return ResponseInfo.noContent();
    }

}
