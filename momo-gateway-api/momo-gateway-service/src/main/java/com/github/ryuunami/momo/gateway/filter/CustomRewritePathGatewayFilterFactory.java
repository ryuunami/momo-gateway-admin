package com.github.ryuunami.momo.gateway.filter;

import com.github.ryuunami.momo.gateway.service.GatewayCacheService;
import com.github.ryuunami.momo.gateway.utils.CustomKeyValueConfig;
import com.github.ryuunami.momo.gateway.utils.RedisKeyUtils;
import com.github.ryuunami.momo.gateway.utils.RouteAttribute;
import com.github.ryuunami.momo.gateway.utils.RouteKeyUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.springframework.cloud.gateway.support.GatewayToStringStyler.filterToStringCreator;

/**
 * 用于路径中的参数转换
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/9/27 13:54
 */
@Slf4j
public class CustomRewritePathGatewayFilterFactory extends AbstractGatewayFilterFactory<CustomKeyValueConfig> {

    private final GatewayCacheService gatewayCacheService;

    public CustomRewritePathGatewayFilterFactory(GatewayCacheService gatewayCacheService) {
        this.gatewayCacheService = gatewayCacheService;
    }

    @Override
    public String name() {
        return RouteKeyUtils.REWRITE_PATH.val();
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


    @Override
    public GatewayFilter apply(CustomKeyValueConfig config) {
        return new GatewayFilter() {
            @Override
            public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
                ServerHttpRequest req = exchange.getRequest();
                String path = req.getURI().getRawPath();
                return Flux.fromIterable(Arrays.asList(config.getKeyValues())).flatMap(keyValue -> {
                    // PS:BusinessId
                    String key = keyValue.getKey();
                    String type = key.split(":")[0];
                    // 例如psid，对应参数6
                    int pathNum = Integer.parseInt(keyValue.getValue());
                    String[] split = path.split("/");
                    if (split.length > pathNum) {
                        String originValue = split[pathNum];
                        return gatewayCacheService.getConvertFromCache(type, originValue)
                                .flatMap(value -> Mono.just(Map.of("originValue", originValue, "value", value)))
                                .switchIfEmpty(Mono.defer(() -> Mono.just(Map.of("originValue", originValue, "value", "NONE"))));
                    }
                    return Mono.just(Map.of("null", ""));
                }).collectList().flatMap(convertList -> {
                    String newPath = path;
                    if (!newPath.endsWith("/")) {
                        newPath = newPath + "/";
                    }
                    for (Map<String, String> kv : convertList) {
                        if (!"NONE".equals(kv.get("value"))) {
                            newPath = newPath.replace("/" + kv.get("originValue") + "/", "/" + kv.get("value") + "/");
                        }
                    }
                    newPath = newPath.substring(0, newPath.length() - 1);
                    exchange.getAttributes().put(RouteAttribute.PATH_MODIFY.val(), newPath);
                    log.info("Path修改前：" + path);
                    log.info("Path修改后：" + newPath);
                    ServerHttpRequest request = req.mutate().path(newPath).build();
                    return chain.filter(exchange.mutate().request(request).build());
                });
            }

            @Override
            public String toString() {
                return filterToStringCreator(CustomRewritePathGatewayFilterFactory.this)
                        .append(config.getKeyValues().length).toString();
            }
        };
    }
}