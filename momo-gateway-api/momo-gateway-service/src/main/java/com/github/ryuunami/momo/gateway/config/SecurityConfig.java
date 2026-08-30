package com.github.ryuunami.momo.gateway.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.web.server.authentication.ServerBearerTokenAuthenticationConverter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import org.springframework.security.web.server.authorization.ServerAccessDeniedHandler;

/**
 * <TODO description class purpose>
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/9/5 18:15
 */
@Configuration
@EnableWebFluxSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final ServerAccessDeniedHandler serverAccessDeniedHandler;
    private final ReactiveJwtDecoder reactiveJwtDecoder;
    private final AccessManager accessManager;
    private final ReactiveStringRedisTemplate reactiveStringRedisTemplate;
    @Value("${gateway.single-token-client:none}")
    private String singleTokenClient;
    @Value("${gateway.allowed-token-invalid:false}")
    private boolean allowedTokenInvalid;
    @Value("${gateway.token-expire-hours:12}")
    private int tokenExpireHours;


    @Bean
    SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        ReactiveAuthenticationManager tokenAuthenticationManager = new AuthenticationManager(
                reactiveJwtDecoder,
                reactiveStringRedisTemplate,
                singleTokenClient,
                allowedTokenInvalid,
                tokenExpireHours
        );
        AuthenticationWebFilter authenticationWebFilter = new AuthenticationWebFilter(tokenAuthenticationManager);
        authenticationWebFilter.setServerAuthenticationConverter(new ServerBearerTokenAuthenticationConverter());
        http.csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> exchanges
                        .anyExchange().access(accessManager)
//                .authorizeExchange(exchanges -> exchanges
//                        .anyExchange().permitAll()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedHandler(serverAccessDeniedHandler)  // 处理 403 权限不足
                        // 401 认证失败由 GlobalExceptionHandler 统一处理
                )
                .addFilterAt(authenticationWebFilter, SecurityWebFiltersOrder.AUTHENTICATION);
        return http.build();
    }

}
