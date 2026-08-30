/*
 * Copyright (c) 2020 pig4cloud Authors. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.github.ryuunami.momo.gateway.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.webflux.error.ErrorWebExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.handler.ResponseStatusExceptionHandler;
import reactor.core.publisher.Mono;

import java.net.ConnectException;
import java.net.URI;

/**
 * 网关异常通用处理器，只作用在webflux 环境下 , 优先级低于 {@link ResponseStatusExceptionHandler} 执行
 */
@Slf4j
@Order(-1)
@Configuration
@RequiredArgsConstructor
public class GlobalExceptionHandler implements ErrorWebExceptionHandler {

    // Spring Boot 4 中通过 JacksonConfig 提供的 ObjectMapper Bean
    private final ObjectMapper objectMapper;


    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();

        if (response.isCommitted()) {
            return Mono.error(ex);
        }

        String title = "网关请求异常";
        HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        
        // 记录详细的异常信息用于调试
        log.error("全局异常处理器捕获异常: 类型={}, 消息={}", ex.getClass().getSimpleName(), ex.getMessage());
        if (ex.getCause() != null) {
            log.error("异常原因: 类型={}, 消息={}", ex.getCause().getClass().getSimpleName(), ex.getCause().getMessage());
        }
        
        // header set
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        
        if (ex.getCause() instanceof ConnectException) {
            httpStatus = HttpStatus.SERVICE_UNAVAILABLE;
        } else if (ex instanceof ResponseStatusException) {
            httpStatus = (HttpStatus) ((ResponseStatusException) ex).getStatusCode();
        } else if (ex instanceof AuthenticationException) {
            title = "认证失败";
            httpStatus = HttpStatus.UNAUTHORIZED;
            // 根据异常消息细化错误类型
            String message = ex.getMessage();
            if (message != null) {
                if (message.contains("expired") || message.contains("过期")) {
                    title = "访问令牌已过期";
                } else if (message.contains("invalid") || message.contains("无效")) {
                    title = "访问令牌无效";
                } else if (message.contains("作废")) {
                    title = "访问令牌已被作废";
                }
            }
        } else if (ex instanceof JwtValidationException) {
            title = "访问令牌验证失败";
            httpStatus = HttpStatus.UNAUTHORIZED;
            // JWT验证异常通常是过期或签名错误
            if (ex.getMessage() != null && ex.getMessage().contains("expired")) {
                title = "访问令牌已过期";
            }
        } else if (ex instanceof BadJwtException){
            title = "访问令牌格式错误";
            httpStatus = HttpStatus.UNAUTHORIZED;
        }
        
        response.getHeaders().setContentType(MediaType.APPLICATION_PROBLEM_JSON);
        final String finalTitle = title;
        final HttpStatus finalHttpStatus = httpStatus;
        
        return response.writeWith(Mono.fromSupplier(() -> {
            DataBufferFactory bufferFactory = response.bufferFactory();
            try {
                response.setStatusCode(finalHttpStatus);
                ProblemDetail problemDetail = ProblemDetail.forStatus(finalHttpStatus.value());
                problemDetail.setTitle(finalTitle);
                problemDetail.setDetail(ex.getMessage());
                problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status"));
                return bufferFactory.wrap(objectMapper.writeValueAsBytes(problemDetail));
            } catch (JsonProcessingException e) {
                log.error("Error writing response", ex);
                return bufferFactory.wrap(new byte[0]);
            }
        }));
    }
    
}
