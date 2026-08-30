package com.github.ryuunami.momo.auth.controller;

import com.github.ryuunami.momo.auth.service.RoleService;
import com.github.ryuunami.momo.common.utils.ResponseInfo;
import com.github.ryuunami.momo.common.utils.ResultObj;
import com.github.ryuunami.momo.common.utils.ResultSet;
import com.github.ryuunami.momo.model.vo.RoleTidyVo;
import com.github.ryuunami.momo.model.vo.RoleVo;
import com.github.ryuunami.momo.model.vo.search.RolePageSearch;
import com.github.ryuunami.momo.model.vo.search.RoleSearch;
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
 * 角色控制器
 *
 * @author ryuunami
 */
@RestController
@RequestMapping("/api/role")
@Tag(name = "角色管理Api")
@RequiredArgsConstructor
@Slf4j
public class RoleController {

    private final RoleService roleService;

    @Operation(summary = "根据id查找角色", description = "根据id查找角色")
    @GetMapping("/{id}")
    public ResponseEntity<ResultObj<RoleVo>> findRoleById(
            @Parameter(description = "角色id") @PathVariable String id) {
        return ResponseInfo.ok(roleService.getRoleById(id));
    }

    @Operation(summary = "角色查询分页列表", description = "角色查询分页列表")
    @GetMapping("/page")
    public ResponseEntity<PagedModel<RoleVo>> rolePage(
            @Parameter(description = "角色分页查询条件") @Validated RolePageSearch search) {
        PagedModel<RoleVo> rolePage = roleService.getRolePage(search);
        return ResponseInfo.ok(rolePage);
    }

    @Operation(summary = "查询角色列表", description = "查询角色列表")
    @GetMapping("/list")
    public ResponseEntity<ResultSet<RoleVo>> roleList(
            @Parameter(description = "角色查询条件") @Validated RoleSearch search) {
        List<RoleVo> roles = roleService.getRoles(search);
        return ResponseInfo.ok(roles);
    }

    @Operation(summary = "查询全部精简角色列表", description = "用于用户分配角色下拉或穿梭框使用")
    @GetMapping("/tidy/list")
    public ResponseEntity<ResultSet<RoleTidyVo>> allRoleTidyList() {
        List<RoleTidyVo> roleTidyList = roleService.getAllRoleTidy();
        return ResponseInfo.ok(roleTidyList);
    }

    @Operation(summary = "根据用户ID查询角色精简列表", description = "根据用户ID查询已分配的角色精简列表")
    @GetMapping("/user/{userId}")
    public ResponseEntity<ResultSet<RoleTidyVo>> findRolesByUserId(
            @Parameter(description = "用户ID") @PathVariable String userId) {
        List<RoleTidyVo> roles = roleService.getRoleTidysByUserId(userId);
        return ResponseInfo.ok(roles);
    }

    @Operation(summary = "增加角色", description = "增加角色")
    @PostMapping
    public ResponseEntity<ResultObj<RoleVo>> add(
            @Parameter(description = "角色信息") @Validated @RequestBody RoleVo vo) {
        HttpHeaders headers = new HttpHeaders();
        RoleVo role = roleService.addRole(vo);
        headers.setLocation(UriComponentsBuilder.newInstance().path("/api/role/{id}")
                .buildAndExpand(role.getRoleId()).toUri());
        return ResponseInfo.created(role, headers);
    }

    @Operation(summary = "保存角色", description = "保存角色")
    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @Parameter(description = "角色id") @PathVariable String id,
            @Parameter(description = "角色信息") @Validated @RequestBody RoleVo vo) {
        vo.setRoleId(id);
        roleService.saveRole(vo);
        return ResponseInfo.noContent();
    }

    @Operation(summary = "删除角色", description = "删除角色")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRole(
            @Parameter(description = "角色id") @PathVariable String id) {
        roleService.deleteRole(id);
        return ResponseInfo.noContent();
    }

    @Operation(summary = "获取角色已分配的资源ID列表", description = "根据角色ID查询已分配的资源ID数组")
    @GetMapping("/{id}/resources")
    public ResponseEntity<ResultSet<String>> getRoleResources(
            @Parameter(description = "角色id") @PathVariable String id) {
        List<String> resourceIds = roleService.getResourceIdsByRoleId(id);
        return ResponseInfo.ok(resourceIds);
    }

    @Operation(summary = "分配角色资源", description = "保存角色的资源权限列表（全量覆盖）")
    @PutMapping("/{id}/resources")
    public ResponseEntity<Void> saveRoleResources(
            @Parameter(description = "角色id") @PathVariable String id,
            @Parameter(description = "资源ID列表") @RequestBody List<String> resourceIds) {
        roleService.saveRoleResources(id, resourceIds);
        return ResponseInfo.noContent();
    }
}
