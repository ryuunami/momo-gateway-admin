package com.github.ryuunami.momo.auth.controller;

import com.github.ryuunami.momo.auth.service.ClientManageService;
import com.github.ryuunami.momo.common.utils.ResponseInfo;
import com.github.ryuunami.momo.common.utils.ResultObj;
import com.github.ryuunami.momo.common.utils.ResultSet;
import com.github.ryuunami.momo.model.vo.ClientManageVo;
import com.github.ryuunami.momo.model.vo.ClientTidyVo;
import com.github.ryuunami.momo.model.vo.search.ClientManagePageSearch;
import com.github.ryuunami.momo.model.vo.search.ClientManageSearch;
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
 * 客户端管理控制器
 *
 * @author ryuunami
 */
@RestController
@RequestMapping("/api/client")
@Tag(name = "客户端管理Api")
@RequiredArgsConstructor
@Slf4j
public class ClientManageController {

    private final ClientManageService clientManageService;

    @Operation(summary = "根据id查找客户端", description = "根据id查找客户端")
    @GetMapping("/{id}")
    public ResponseEntity<ResultObj<ClientManageVo>> findClientManageById(
            @Parameter(description = "客户端管理id") @PathVariable String id) {
        return ResponseInfo.ok(clientManageService.getClientManageById(id));
    }

    @Operation(summary = "客户端查询分页列表", description = "客户端查询分页列表")
    @GetMapping("/page")
    public ResponseEntity<PagedModel<ClientManageVo>> clientManagePage(
            @Parameter(description = "客户端分页查询条件") @Validated ClientManagePageSearch search) {
        PagedModel<ClientManageVo> clientManagePage = clientManageService.getClientManagePage(search);
        return ResponseInfo.ok(clientManagePage);
    }

    @Operation(summary = "查询客户端列表", description = "查询客户端列表")
    @GetMapping("/list")
    public ResponseEntity<ResultSet<ClientManageVo>> clientManageList(
            @Parameter(description = "客户端查询条件") @Validated ClientManageSearch search) {
        List<ClientManageVo> clientManages = clientManageService.getClientManages(search);
        return ResponseInfo.ok(clientManages);
    }

    @Operation(summary = "查询客户端列表(选择用)", description = "查询客户端列表(选择用)")
    @GetMapping("/choose")
    public ResponseEntity<ResultSet<ClientTidyVo>> clientManageList() {
        List<ClientTidyVo> clientManages = clientManageService.getClientForChoose();
        return ResponseInfo.ok(clientManages);
    }

    @Operation(summary = "增加客户端", description = "增加客户端")
    @PostMapping
    public ResponseEntity<ResultObj<ClientManageVo>> add(
            @Parameter(description = "客户端信息") @Validated @RequestBody ClientManageVo vo) {
        HttpHeaders headers = new HttpHeaders();
        ClientManageVo clientManage = clientManageService.addClientManage(vo);
        headers.setLocation(UriComponentsBuilder.newInstance().path("/api/client/{id}")
                .buildAndExpand(clientManage.getClientManageId()).toUri());
        return ResponseInfo.created(clientManage, headers);
    }

    @Operation(summary = "保存客户端", description = "保存客户端")
    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @Parameter(description = "客户端管理id") @PathVariable String id,
            @Parameter(description = "客户端信息") @Validated @RequestBody ClientManageVo vo) {
        vo.setClientManageId(id);
        clientManageService.saveClientManage(vo);
        return ResponseInfo.noContent();
    }

    @Operation(summary = "删除客户端", description = "删除客户端")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClientManage(
            @Parameter(description = "客户端管理id") @PathVariable String id) {
        clientManageService.deleteClientManage(id);
        return ResponseInfo.noContent();
    }

    @Operation(summary = "客户端发布/取消注册", description = "发布或取消注册到 OAuth2.1 (oauth2_registered_client 表)，传入clientManageId和enable（1: 注册成oauth2.1客户端，0: 取消注册）")
    @PutMapping("/publish")
    public ResponseEntity<Void> changePublishStatus(
            @Parameter(description = "客户端管理ID") @RequestParam String clientManageId,
            @Parameter(description = "状态：1-注册成oauth2.1客户端，0-取消注册") @RequestParam Integer enable) {
        clientManageService.changePublishStatus(clientManageId, enable);
        return ResponseInfo.noContent();
    }

    @Operation(summary = "根据ID客户端发布/取消注册", description = "根据路径ID发布或取消注册到 OAuth2.1，传入路径ID和enable（1: 注册成oauth2.1客户端，0: 取消注册）")
    @PutMapping("/{id}/publish")
    public ResponseEntity<Void> changePublishStatusById(
            @Parameter(description = "客户端管理ID") @PathVariable String id,
            @Parameter(description = "状态：1-注册成oauth2.1客户端，0-取消注册") @RequestParam Integer enable) {
        clientManageService.changePublishStatus(id, enable);
        return ResponseInfo.noContent();
    }
}
