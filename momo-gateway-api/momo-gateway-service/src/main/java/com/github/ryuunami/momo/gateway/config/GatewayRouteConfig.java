package com.github.ryuunami.momo.gateway.config;

import cn.com.eui.exchange.gateway.filter.*;
import cn.com.eui.exchange.gateway.service.AuthorityService;
import cn.com.eui.exchange.gateway.service.ExchangeCacheService;
import cn.com.eui.exchange.gateway.support.CustomKeyValueConverter;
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

    private final ExchangeCacheService exchangeCacheService;

    @Bean
    public CustomKeyValueConverter customKeyValueConverter() {
        return new CustomKeyValueConverter();
    }

    @Bean
    @ConditionalOnEnabledFilter
    public CustomModifyRequestBodyGatewayFilterFactory customModifyRequestBodyGatewayFilterFactory() {
        return new CustomModifyRequestBodyGatewayFilterFactory(exchangeCacheService);
    }

    @Bean
    @ConditionalOnEnabledFilter
    public CustomModifyResponseBodyGatewayFilterFactory customModifyResponseBodyGatewayFilterFactory(
            ServerCodecConfigurer codecConfigurer, Set<MessageBodyDecoder> bodyDecoders,
            Set<MessageBodyEncoder> bodyEncoders) {
        return new CustomModifyResponseBodyGatewayFilterFactory(codecConfigurer.getReaders(),
                bodyDecoders,
                bodyEncoders,
                exchangeCacheService);
    }

    @Bean
    @ConditionalOnEnabledFilter
    public CustomRewritePathGatewayFilterFactory customRewritePathGatewayFilterFactory() {
        return new CustomRewritePathGatewayFilterFactory(exchangeCacheService);
    }

    @Bean
    @ConditionalOnEnabledFilter
    public CustomModifyRequestParameterGatewayFilterFactory customModifyRequestParameterGatewayFilterFactory() {
        return new CustomModifyRequestParameterGatewayFilterFactory(exchangeCacheService);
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
    public CustomSubRouteGatewayFilterFactory customSubRouteGatewayFilterFactory() {
        return new CustomSubRouteGatewayFilterFactory(reactiveStringRedisTemplate);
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
                exchangeCacheService);
    }

    @Bean
    @ConditionalOnEnabledFilter
    public CustomFilterRequestParameterGatewayFilterFactory customFilterRequestParameterGatewayFilterFactory() {
        return new CustomFilterRequestParameterGatewayFilterFactory(exchangeCacheService);
    }

    //    @Bean
//    public RouteLocator routes(RouteLocatorBuilder builder) {
//        RouteLocator build = builder.routes()
//                .route("zhps-core-service", r -> r.path("/zhps/**")
//                        .filters(f -> f
////                                .modifyRequestBody(String.class, String.class, MediaType.APPLICATION_JSON_VALUE,
////                                        (exchange, s) -> {
////                                            JSONObject jsonObject = JSONObject.parseObject(s);
////                                            if (jsonObject.containsKey("productsName")) {
////                                                jsonObject.put("productsName", "JINZI");
////                                            }
////                                            return Mono.just(jsonObject.toJSONString());
////                                        }
////                                )
//                                        .modifyResponseBody(String.class, String.class,
//                                                (exchange, s) -> {
//                                                    JSONObject jsonObject = JSONObject.parseObject(s);
//                                                    if (jsonObject.containsKey("productsName")) {
//                                                        jsonObject.put("productsName", "JINZI1");
//                                                    }
//                                                    return Mono.just(jsonObject.toJSONString());
//                                                })
//                                        .addRequestHeader("X-DDS", "LLL")
//                        )
//                        .uri("http://192.168.1.40:17521"))
//                .build();
//        return build;
//    }
}
