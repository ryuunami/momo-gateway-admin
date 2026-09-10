package com.github.ryuunami.momo.gateway.config;

import com.github.ryuunami.momo.gateway.filter.*;
import com.github.ryuunami.momo.gateway.service.AuthorityService;
import com.github.ryuunami.momo.gateway.service.GatewayCacheService;
import com.github.ryuunami.momo.gateway.utils.CustomKeyValueConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.config.conditional.ConditionalOnEnabledFilter;
import org.springframework.cloud.gateway.filter.factory.rewrite.MessageBodyDecoder;
import org.springframework.cloud.gateway.filter.factory.rewrite.MessageBodyEncoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.codec.ServerCodecConfigurer;

import java.util.Set;

/**
 * <TODO description class purpose>
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/9/8 16:54
 */
@Configuration
@RequiredArgsConstructor
public class GatewayRouteConfig {

    private final ReactiveStringRedisTemplate reactiveStringRedisTemplate;

    private final AuthorityService authorityService;

    private final GatewayCacheService gatewayCacheService;

    @Bean
    public CustomKeyValueConverter customKeyValueConverter() {
        return new CustomKeyValueConverter();
    }

    @Bean
    @ConditionalOnEnabledFilter
    public CustomModifyRequestBodyGatewayFilterFactory customModifyRequestBodyGatewayFilterFactory() {
        return new CustomModifyRequestBodyGatewayFilterFactory(gatewayCacheService);
    }

    @Bean
    @ConditionalOnEnabledFilter
    public CustomModifyResponseBodyGatewayFilterFactory customModifyResponseBodyGatewayFilterFactory(
            ServerCodecConfigurer codecConfigurer, Set<MessageBodyDecoder> bodyDecoders,
            Set<MessageBodyEncoder> bodyEncoders) {
        return new CustomModifyResponseBodyGatewayFilterFactory(codecConfigurer.getReaders(),
                bodyDecoders,
                bodyEncoders,
                gatewayCacheService);
    }

    @Bean
    @ConditionalOnEnabledFilter
    public CustomRewritePathGatewayFilterFactory customRewritePathGatewayFilterFactory() {
        return new CustomRewritePathGatewayFilterFactory(gatewayCacheService);
    }

    @Bean
    @ConditionalOnEnabledFilter
    public CustomModifyRequestParameterGatewayFilterFactory customModifyRequestParameterGatewayFilterFactory() {
        return new CustomModifyRequestParameterGatewayFilterFactory(gatewayCacheService);
    }

    @Bean
    @ConditionalOnEnabledFilter
    public CustomModifyRequestHeaderGatewayFilterFactory customModifyRequestHeaderGatewayFilterFactory() {
        return new CustomModifyRequestHeaderGatewayFilterFactory();
    }

    @Bean
    @ConditionalOnEnabledFilter
    public CustomModifyAuthorizationGatewayFilterFactory customModifyAuthorizationGatewayFilterFactory() {
        return new CustomModifyAuthorizationGatewayFilterFactory(reactiveStringRedisTemplate, authorityService);
    }


    @Bean
    @ConditionalOnEnabledFilter
    public CustomFilterResponseBodyGatewayFilterFactory customFilterResponseBodyGatewayFilterFactory(
            ServerCodecConfigurer codecConfigurer,
            Set<MessageBodyDecoder> bodyDecoders,
            Set<MessageBodyEncoder> bodyEncoders) {
        return new CustomFilterResponseBodyGatewayFilterFactory(codecConfigurer.getReaders(),
                bodyDecoders,
                bodyEncoders,
                gatewayCacheService);
    }

    @Bean
    @ConditionalOnEnabledFilter
    public CustomFilterRequestParameterGatewayFilterFactory customFilterRequestParameterGatewayFilterFactory() {
        return new CustomFilterRequestParameterGatewayFilterFactory(gatewayCacheService);
    }

}
