package com.github.ryuunami.momo.gateway.filter;

import com.alibaba.fastjson2.JSON;
import com.github.ryuunami.momo.gateway.utils.CustomKeyValue;
import com.github.ryuunami.momo.gateway.utils.CustomKeyValueConfig;
import com.github.ryuunami.momo.gateway.utils.RouteAttribute;
import com.github.ryuunami.momo.gateway.utils.RouteKeyUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.style.ToStringCreator;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.springframework.cloud.gateway.support.GatewayToStringStyler.filterToStringCreator;

/**
 * <TODO description class purpose>
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/9/28 9:57
 */
@Slf4j
public class CustomModifyRequestHeaderGatewayFilterFactory extends AbstractGatewayFilterFactory<CustomKeyValueConfig> {
    @Override
    public GatewayFilter apply(CustomKeyValueConfig config) {
        return new GatewayFilter() {
            @Override
            public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
                MultiValueMap<String, String> values = new LinkedMultiValueMap<>();
                for (CustomKeyValue keyValue : config.getKeyValues()) {
                    values.put(keyValue.getKey(), List.of(keyValue.getValue()));
                    log.info("Header、Authorization修改后：" + keyValue.getValue());
                }
                exchange.getAttributes().put(RouteAttribute.HEADER_MODIFY.val(), JSON.toJSONString(values));
                ServerHttpRequest request = exchange.getRequest().mutate()
                        .headers(httpHeaders -> {
                            values.forEach((k, v) -> httpHeaders.remove(k));
                            values.forEach(httpHeaders::addAll);
                        }).build();
                return chain.filter(exchange.mutate().request(request).build());
            }

            @Override
            public String toString() {
                ToStringCreator toStringCreator = filterToStringCreator(
                        CustomModifyRequestHeaderGatewayFilterFactory.this);
                for (CustomKeyValue keyValue : config.getKeyValues()) {
                    toStringCreator.append(keyValue.getKey(), keyValue.getValue());
                }
                return toStringCreator.toString();
            }
        };
    }


    @Override
    public String name() {
        return RouteKeyUtils.MODIFY_REQUEST_HEADER.val();
    }

    @Override
    public ShortcutType shortcutType() {
        return ShortcutType.GATHER_LIST;
    }

    @Override
    public List<String> shortcutFieldOrder() {
        return List.of("keyValues");
    }


    @Override
    public CustomKeyValueConfig newConfig() {
        return new CustomKeyValueConfig();
    }

    @Override
    public Class<CustomKeyValueConfig> getConfigClass() {
        return CustomKeyValueConfig.class;
    }
}
