package com.github.ryuunami.momo.gateway.controller;

import com.github.ryuunami.momo.gateway.service.ConfCodeService;
import com.github.ryuunami.momo.gateway.vo.ConfCodeVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 代码表用控制器
 *
 * @author ryuunami
 */
@RestController
@RequestMapping("/gateway/conf/code")
@Slf4j
@RequiredArgsConstructor
public class ConfCodeController {

    private final ConfCodeService confCodeService;

    @Operation(summary = "代码表标识", description = "代码表标识，参照CodeType枚举类")
    @GetMapping("/{type}")
    public Mono<ResponseEntity<List<ConfCodeVo>>> findByType(
            @Parameter(description = "代码表标识") @PathVariable String type) {
        return confCodeService.getCodeData(type).map(ResponseEntity::ok);
    }
}
