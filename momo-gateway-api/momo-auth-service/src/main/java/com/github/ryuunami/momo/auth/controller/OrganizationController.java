package com.github.ryuunami.momo.auth.controller;

import com.github.ryuunami.momo.auth.service.OrganizationService;
import com.github.ryuunami.momo.common.utils.ResponseInfo;
import com.github.ryuunami.momo.common.utils.ResultObj;
import com.github.ryuunami.momo.common.utils.ResultSet;
import com.github.ryuunami.momo.model.vo.AsyncTreeVo;
import com.github.ryuunami.momo.model.vo.OrganizationVo;
import com.github.ryuunami.momo.model.vo.TreeListVo;
import com.github.ryuunami.momo.model.vo.search.OrganizationPageSearch;
import com.github.ryuunami.momo.model.vo.search.OrganizationSearch;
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
 * 组织机构控制器
 *
 * @author ryuunami
 */
@RestController
@RequestMapping("/api/org")
@Tag(name = "机构管理Api")
@RequiredArgsConstructor
@Slf4j
public class OrganizationController {

    private final OrganizationService organizationService;

    @Operation(summary = "根据id查找机构", description = "根据id查找机构")
    @GetMapping("/{id}")
    public ResponseEntity<ResultObj<OrganizationVo>> findOrganById(
            @Parameter(description = "机构id") @PathVariable String id) {
        return ResponseInfo.ok(organizationService.getOrganizationById(id));
    }

    @Operation(summary = "机构查询分页列表", description = "机构查询分页列表")
    @GetMapping("/page")
    public ResponseEntity<PagedModel<OrganizationVo>> organPage(
            @Parameter(description = "机构分页查询条件") OrganizationPageSearch search) {
        PagedModel<OrganizationVo> organPage = organizationService.getOrganizationPage(search);
        return ResponseInfo.ok(organPage);
    }

    @Operation(summary = "查询机构列表", description = "查询机构列表")
    @GetMapping("/list")
    public ResponseEntity<ResultSet<OrganizationVo>> organList(
            @Parameter(description = "机构查询条件") OrganizationSearch search) {
        List<OrganizationVo> organs = organizationService.getOrganizations(search);
        return ResponseInfo.ok(organs);
    }

    @Operation(summary = "机构查询树", description = "机构查询树")
    @GetMapping("/tree")
    public ResponseEntity<ResultSet<TreeListVo>> organTree() {
        List<TreeListVo> treeList = organizationService.getOrganizationTree();
        return ResponseInfo.ok(treeList);
    }

    @Operation(summary = "机构查询异步树", description = "父级机构id")
    @GetMapping("/async/tree/{id}")
    public ResponseEntity<ResultSet<AsyncTreeVo>> organAsyncTree(
            @Parameter(description = "父级机构id（根节点传 0）") @PathVariable String id) {
        List<AsyncTreeVo> organList = organizationService.getAsyncOrganizationTree(id);
        return ResponseInfo.ok(organList);
    }

    @Operation(summary = "增加机构", description = "增加机构")
    @PostMapping
    public ResponseEntity<ResultObj<OrganizationVo>> add(
            @Parameter(description = "机构信息") @Validated @RequestBody OrganizationVo vo) {
        HttpHeaders headers = new HttpHeaders();
        OrganizationVo org = organizationService.addOrganization(vo);
        headers.setLocation(UriComponentsBuilder.newInstance().path("/api/org/{id}")
                .buildAndExpand(org.getOrgId()).toUri());
        return ResponseInfo.created(org, headers);
    }

    @Operation(summary = "保存机构", description = "保存机构")
    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @Parameter(description = "机构id") @PathVariable String id,
            @Parameter(description = "机构信息") @Validated @RequestBody OrganizationVo vo) {
        vo.setOrgId(id);
        organizationService.saveOrganization(vo);
        return ResponseInfo.noContent();
    }

    @Operation(summary = "删除机构", description = "删除机构")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrgan(
            @Parameter(description = "机构id") @PathVariable String id) {
        organizationService.deleteOrganization(id);
        return ResponseInfo.noContent();
    }
}
