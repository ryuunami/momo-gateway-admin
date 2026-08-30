package com.github.ryuunami.momo.auth.controller;

import com.github.ryuunami.momo.auth.service.UserService;
import com.github.ryuunami.momo.common.utils.ResponseInfo;
import com.github.ryuunami.momo.common.utils.ResultObj;
import com.github.ryuunami.momo.common.utils.ResultSet;
import com.github.ryuunami.momo.model.vo.UserPasswordChangeVo;
import com.github.ryuunami.momo.model.vo.UserPasswordResetVo;
import com.github.ryuunami.momo.model.vo.UserVo;
import com.github.ryuunami.momo.model.vo.search.UserPageSearch;
import com.github.ryuunami.momo.model.vo.search.UserSearch;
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
 * 用户控制器
 *
 * @author ryuunami
 */
@RestController
@RequestMapping("/api/user")
@Tag(name = "用户管理Api")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    @Operation(summary = "根据id查找用户", description = "根据id查找用户")
    @GetMapping("/{id}")
    public ResponseEntity<ResultObj<UserVo>> findUserById(
            @Parameter(description = "用户id") @PathVariable String id) {
        return ResponseInfo.ok(userService.getUserById(id));
    }

    @Operation(summary = "用户查询分页列表", description = "用户查询分页列表")
    @GetMapping("/page")
    public ResponseEntity<PagedModel<UserVo>> userPage(
            @Parameter(description = "用户分页查询条件") @Validated UserPageSearch search) {
        PagedModel<UserVo> userPage = userService.getUserPage(search);
        return ResponseInfo.ok(userPage);
    }

    @Operation(summary = "查询用户列表", description = "查询用户列表")
    @GetMapping("/list")
    public ResponseEntity<ResultSet<UserVo>> userList(
            @Parameter(description = "用户查询条件") @Validated UserSearch search) {
        List<UserVo> users = userService.getUsers(search);
        return ResponseInfo.ok(users);
    }

    @Operation(summary = "增加用户", description = "增加用户")
    @PostMapping
    public ResponseEntity<ResultObj<UserVo>> add(
            @Parameter(description = "用户信息") @Validated @RequestBody UserVo vo) {
        HttpHeaders headers = new HttpHeaders();
        UserVo user = userService.addUser(vo);
        headers.setLocation(UriComponentsBuilder.newInstance().path("/api/user/{id}")
                .buildAndExpand(user.getUserId()).toUri());
        return ResponseInfo.created(user, headers);
    }

    @Operation(summary = "保存用户", description = "保存用户")
    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @Parameter(description = "用户id") @PathVariable String id,
            @Parameter(description = "用户信息") @Validated @RequestBody UserVo vo) {
        vo.setUserId(id);
        userService.saveUser(vo);
        return ResponseInfo.noContent();
    }

    @Operation(summary = "删除用户", description = "删除用户")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "用户id") @PathVariable String id) {
        userService.deleteUser(id);
        return ResponseInfo.noContent();
    }

    @Operation(summary = "修改密码", description = "用户自主修改密码（需校验原密码）")
    @PutMapping("/password/change")
    public ResponseEntity<Void> changePassword(
            @Parameter(description = "修改密码信息") @Validated @RequestBody UserPasswordChangeVo vo) {
        userService.changePassword(vo);
        return ResponseInfo.noContent();
    }

    @Operation(summary = "重置密码", description = "管理员重置指定用户密码")
    @PutMapping("/{id}/password/reset")
    public ResponseEntity<Void> resetPassword(
            @Parameter(description = "用户id") @PathVariable String id,
            @Parameter(description = "重置密码信息") @Validated @RequestBody UserPasswordResetVo vo) {
        vo.setUserId(id);
        userService.resetPassword(vo);
        return ResponseInfo.noContent();
    }

    @Operation(summary = "获取用户已分配的角色ID列表", description = "根据用户ID查询已分配的角色ID数组")
    @GetMapping("/{id}/roles")
    public ResponseEntity<ResultSet<String>> getUserRoles(
            @Parameter(description = "用户id") @PathVariable String id) {
        List<String> roleIds = userService.getRoleIdsByUserId(id);
        return ResponseInfo.ok(roleIds);
    }

    @Operation(summary = "分配用户角色", description = "保存用户的角色列表（全量覆盖）")
    @PutMapping("/{id}/roles")
    public ResponseEntity<Void> saveUserRoles(
            @Parameter(description = "用户id") @PathVariable String id,
            @Parameter(description = "角色ID列表") @RequestBody List<String> roleIds) {
        userService.saveUserRoles(id, roleIds);
        return ResponseInfo.noContent();
    }

    @Operation(summary = "启用/停用用户", description = "单独启用或停用用户（enable: 1-启用，0-停用）")
    @PutMapping("/{id}/enable")
    public ResponseEntity<Void> changeUserEnable(
            @Parameter(description = "用户id") @PathVariable String id,
            @Parameter(description = "启用状态：1-启用，0-停用") @RequestParam String enable) {
        userService.changeUserEnable(id, enable);
        return ResponseInfo.noContent();
    }
}
