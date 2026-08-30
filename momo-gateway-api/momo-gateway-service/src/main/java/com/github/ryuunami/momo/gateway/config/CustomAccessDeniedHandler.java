package com.github.ryuunami.momo.gateway.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.server.authorization.ServerAccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URI;

/**
 * 自定义权限拒绝处理器
 * 当用户认证成功但权限不足时（403），统一返回格式化的错误信息
 *
 * @author bo.liu
 * @since 2026/1/28
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CustomAccessDeniedHandler implements ServerAccessDeniedHandler {

    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, AccessDeniedException denied) {
        String requestPath = exchange.getRequest().getURI().getPath();
        String method = exchange.getRequest().getMethod().toString();
        
        log.warn("权限拒绝 - 路径: {}, 方法: {}, 原因: {}", requestPath, method, denied.getMessage());

        return Mono.fromRunnable(() -> {
            exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
            exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_PROBLEM_JSON);
        }).then(exchange.getResponse().writeWith(Mono.fromSupplier(() -> {
            DataBufferFactory bufferFactory = exchange.getResponse().bufferFactory();
            
            try {
                // 使用与 GlobalExceptionHandler 相同的格式
                ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.FORBIDDEN.value());
                problemDetail.setTitle("权限不足");
                problemDetail.setDetail(String.format("您没有访问该资源的权限: %s %s", method, requestPath));
                problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/403"));
                
                return bufferFactory.wrap(objectMapper.writeValueAsBytes(problemDetail));
            } catch (JsonProcessingException e) {
                log.error("序列化权限拒绝响应失败", e);
                return bufferFactory.wrap(new byte[0]);
            }
        })));
    }
}

