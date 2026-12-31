package com.github.ryuunami.momo.log.controller;

import com.github.ryuunami.momo.common.utils.ResponseInfo;
import com.github.ryuunami.momo.log.service.LogService;
import com.github.ryuunami.momo.log.vo.AccessLogVo;
import com.github.ryuunami.momo.log.vo.LoginLogVo;
import com.github.ryuunami.momo.log.vo.search.AccessLogSearch;
import com.github.ryuunami.momo.log.vo.search.LoginLogSearch;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 日志管理与查询控制器
 *
 * @author ryuunami
 */
@RestController
@RequestMapping("/api/log")
@Tag(name = "日志查询Api")
@RequiredArgsConstructor
@Slf4j
public class LogController {

    private final LogService logService;

    @Operation(summary = "分页查询访问日志", description = "支持根据客户端ID、登录账号、访问路径、请求方法、时间范围等多条件分页查询网关访问日志")
    @GetMapping("/access/page")
    public ResponseEntity<PagedModel<AccessLogVo>> queryAccessPagesLogs(
            @Parameter(description = "访问日志分页查询条件") @Validated AccessLogSearch search) {
        PagedModel<AccessLogVo> pages = logService.queryAccessPagesLogs(search);
        return ResponseInfo.ok(pages);
    }

    @Operation(summary = "分页查询登录日志", description = "支持根据客户端ID、登录账号、机构代码、时间范围等多条件分页查询网关登录日志")
    @GetMapping("/login/page")
    public ResponseEntity<PagedModel<LoginLogVo>> queryLoginPagesLogs(
            @Parameter(description = "登录日志分页查询条件") @Validated LoginLogSearch queryModel) {
        PagedModel<LoginLogVo> pages = logService.queryLoginPagesLogs(queryModel);
        return ResponseInfo.ok(pages);
    }
}
