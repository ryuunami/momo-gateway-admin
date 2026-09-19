package com.github.ryuunami.momo.gateway.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 用户信息取得
 *
 * @author bo.liu
 * @since 2023/11/21 9:58
 */
@Component
@Slf4j
public class TokenUser {

    /**
     * 从响应式安全上下文中获取当前登录用户信息
     */
    public Mono<JwtCreateInfo> getUserInfo() {
        return ReactiveSecurityContextHolder.getContext()
                .flatMap(sc -> {
                    Authentication authentication = sc.getAuthentication();

                    // 检查认证对象类型
                    if (authentication instanceof JwtAuthenticationToken jwtAuth) {
                        // 从 JwtAuthenticationToken 直接获取已验签的 Jwt 对象
                        Jwt jwt = jwtAuth.getToken();
                        log.debug("从SecurityContext获取Token成功 - 用户: {}", jwt.getClaimAsString("id"));
                        return Mono.just(toJwtCreateInfo(jwt));
                    } else {
                        log.warn("认证对象不是JwtAuthenticationToken类型: {}",
                                authentication != null ? authentication.getClass().getName() : "null");
                        return Mono.error(new IllegalStateException("无法获取JWT Token"));
                    }
                })
                .doOnError(error -> log.error("获取用户信息失败", error));
    }

    /**
     * 直接从 Spring Security 的 Jwt 实体中提取 claims
     * 纯内存读取，避免重复读磁盘公钥及二次验签
     *
     * @param jwt 已验签的 JWT 对象
     * @return JwtCreateInfo 用户信息
     */
    public JwtCreateInfo toJwtCreateInfo(Jwt jwt) {
        if (jwt == null) {
            return new JwtCreateInfo();
        }

        // 提取角色权限，兼容 authorities (集合) 与 auth (逗号分隔字符串)
        String roles = null;
        Object authoritiesClaim = jwt.getClaim("authorities");
        if (authoritiesClaim instanceof Collection<?> authList) {
            roles = authList.stream()
                    .filter(Objects::nonNull)
                    .map(Object::toString)
                    .map(String::trim)
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.joining(","));
        } else if (jwt.hasClaim("auth")) {
            roles = jwt.getClaimAsString("auth");
        }

        // 提取 scope，兼容 Collection 与 String
        String scope = null;
        Object scopeClaim = jwt.getClaim("scope");
        if (scopeClaim instanceof Collection<?> scopeList) {
            scope = scopeList.stream()
                    .filter(Objects::nonNull)
                    .map(Object::toString)
                    .map(String::trim)
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.joining(","));
        } else if (scopeClaim instanceof String scopeStr) {
            scope = scopeStr;
        }

        return JwtCreateInfo.builder()
                .userId(jwt.getClaimAsString("id"))
                .loginId(jwt.getClaimAsString("loginId"))
                .userName(jwt.getClaimAsString("realName"))
                .roles(roles)
                .clientId(jwt.getClaimAsString("client_id"))
                .orgId(jwt.getClaimAsString("orgId"))
                .orgName(jwt.getClaimAsString("orgName"))
                .orgCode(jwt.getClaimAsString("orgCode"))
                .scope(scope)
                .build();
    }
}
