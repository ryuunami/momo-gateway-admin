package com.github.ryuunami.momo.gateway.filter;

import com.github.ryuunami.momo.gateway.service.GatewayCacheService;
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
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.springframework.cloud.gateway.support.GatewayToStringStyler.filterToStringCreator;

/**
 * 修改请求参数过滤器
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/9/27 18:06
 */
@Slf4j
public class CustomModifyRequestParameterGatewayFilterFactory extends AbstractGatewayFilterFactory<CustomKeyValueConfig> {

    private final GatewayCacheService gatewayCacheService;

    public CustomModifyRequestParameterGatewayFilterFactory(GatewayCacheService gatewayCacheService) {
        this.gatewayCacheService = gatewayCacheService;
    }

    @Override
    public GatewayFilter apply(CustomKeyValueConfig config) {
        return new GatewayFilter() {
            @Override
            public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
                URI uri = exchange.getRequest().getURI();
                MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<>(exchange.getRequest().getQueryParams());
                String originalQuery = uri.getRawQuery();
                if (!StringUtils.hasText(originalQuery)) {
                    return chain.filter(exchange);
                }
                return Flux.fromIterable(Arrays.asList(config.getKeyValues())).flatMap(keyValue -> {
                    // PS:BusinessId
                    String key = keyValue.getKey();
                    String type = key.split(":")[0];
                    String businessId = key.split(":")[1];
                    // 例如psid，对应参数psid=123456
                    String paramKey = keyValue.getValue();
                    List<String> originValues = queryParams.get(paramKey);
                    if (originValues != null && !originValues.isEmpty()) {
                        String originValue = originValues.get(0);
                        return gatewayCacheService.getConvertFromCache(type, originValue)
                                .flatMap(value -> Mono.just(Map.of("key", paramKey, "originValue", originValue, "value", value)))
                                .switchIfEmpty(Mono.defer(() -> Mono.just(Map.of("key", paramKey, "originValue", originValue, "value", "NONE"))));
                    }
                    return Mono.just(Map.of("key", paramKey, "value", ""));
                }).collectList().flatMap(convertList -> {
                    String newParam = originalQuery;
                    for (Map<String, String> kv : convertList) {
                        if (!"NONE".equals(kv.get("value"))) {
                            newParam = newParam.replace(kv.get("key") + "=" + kv.get("originValue"), kv.get("key") + "=" + kv.get("value"));
                        }
                    }
                    exchange.getAttributes().put(RouteAttribute.PARAM_MODIFY.val(), newParam);
                    log.info("Query修改前：" + originalQuery);
                    log.info("Query修改后：" + newParam);
                    try {
                        URI newUri = UriComponentsBuilder.fromUri(uri).replaceQuery(newParam).build(true).toUri();
                        ServerHttpRequest request = exchange.getRequest().mutate().uri(newUri).build();
                        return chain.filter(exchange.mutate().request(request).build());
                    } catch (RuntimeException ex) {
                        throw new IllegalStateException("Invalid URI query: \"" + originalQuery.toString() + "\"");
                    }

                });
            }

            @Override
            public String toString() {
                ToStringCreator toStringCreator = filterToStringCreator(
                        CustomModifyRequestParameterGatewayFilterFactory.this);
                for (CustomKeyValue keyValue : config.getKeyValues()) {
                    toStringCreator.append(keyValue.getKey(), keyValue.getValue());
                }
                return toStringCreator.toString();
            }
        };
    }

    @Override
    public String name() {
        return RouteKeyUtils.MODIFY_REQUEST_PARAMETER.val();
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
