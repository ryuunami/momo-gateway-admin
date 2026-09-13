package com.github.ryuunami.momo.gateway.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * 服务状态
 * @author ryuunami
 */

@RestController
@RequestMapping("/gateway/state")
@Slf4j
@RequiredArgsConstructor
public class StateController {

    @RequestMapping("/health")
    public Mono<Map<String, String>> health() {
        return Mono.just(Map.of("status", "UP"));
    }
}
