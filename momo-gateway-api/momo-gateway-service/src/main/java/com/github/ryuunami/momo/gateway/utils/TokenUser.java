package com.github.ryuunami.momo.gateway.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import reactor.core.publisher.Mono;

/**
 * 用户信息取得
 *
 * @author bo.liu
 * @since 2023/11/21 9:58
 * @return
 */
@Configuration
@Slf4j
public class TokenUser {
    public Mono<JwtCreateInfo> getUserInfo() {
        return ReactiveSecurityContextHolder.getContext()
                .flatMap(sc -> {
                    Authentication authentication = sc.getAuthentication();
                    
                    // 检查认证对象类型
                    if (authentication instanceof JwtAuthenticationToken jwtAuth) {
                        // 从 JwtAuthenticationToken 获取 Jwt 对象
                        Jwt jwt = jwtAuth.getToken();
                        // 获取原始的 token 字符串
                        String tokenValue = jwt.getTokenValue();
                        
                        log.debug("从SecurityContext获取Token - 用户: {}, Token长度: {}", 
                                jwt.getClaimAsString("id"), tokenValue.length());
                        
                        return Mono.just(JwtUtils.convertJwt(tokenValue));
                    } else {
                        log.warn("认证对象不是JwtAuthenticationToken类型: {}", 
                                authentication != null ? authentication.getClass().getName() : "null");
                        return Mono.error(new IllegalStateException("无法获取JWT Token"));
                    }
                })
                .doOnError(error -> log.error("获取用户信息失败", error));
    }
}
