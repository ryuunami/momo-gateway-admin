package com.github.ryuunami.momo.gateway.filter;

import com.github.ryuunami.momo.gateway.service.GatewayCacheService;
import com.github.ryuunami.momo.gateway.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.style.ToStringCreator;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

import java.net.URI;
import java.util.List;

import static org.springframework.cloud.gateway.support.GatewayToStringStyler.filterToStringCreator;

/**
 * 修改请求参数过滤器
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/9/27 18:06
 */
@Slf4j
public class CustomFilterRequestParameterGatewayFilterFactory extends AbstractGatewayFilterFactory<CustomKeyValueConfig> {

    private final GatewayCacheService gatewayCacheService;

    public CustomFilterRequestParameterGatewayFilterFactory(GatewayCacheService gatewayCacheService) {
        this.gatewayCacheService = gatewayCacheService;
    }

    @Override
    public GatewayFilter apply(CustomKeyValueConfig config) {
        return new GatewayFilter() {
            @Override
            public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
                URI uri = exchange.getRequest().getURI();
                String originalQuery = uri.getRawQuery();
                // 过滤配置取得
                Tuple2<String, String> filterT2 =
                        RouteUtil.checkHeaderRtnFilter(exchange.getRequest().getHeaders(), config.getKeyValues());
                if (filterT2 == null) {
                    return chain.filter(exchange);
                }
                String type = filterT2.getT1();
                String path = filterT2.getT2();
                // 对应信息取得
                List<String> headerAuths = exchange.getRequest().getHeaders().get("Authorization");
                final String originToken = headerAuths == null || headerAuths.isEmpty() ? "" :
                        headerAuths.getFirst().replace("Bearer ", "").replace("bearer", "");
                JwtCreateInfo jwtCreateInfo = JwtUtils.convertJwt(originToken);
                Mono<String> relations = gatewayCacheService.getFilterFromCache(
                                type, jwtCreateInfo.getOrgId())
                        .map(relation -> String.join(",", relation))
                        .switchIfEmpty(Mono.defer(() -> Mono.just("NONE")));
                return relations.flatMap(relation -> {
                    String newParam = originalQuery;
                    relation = StringUtils.hasText(relation) ? relation : "NONE";
                    if (StringUtils.hasText(originalQuery)) {
                        newParam = newParam + "&" + path + "=" + relation;
                    } else {
                        newParam = path + "=" + relation;
                    }
                    log.info("Request过滤修改前：" + originalQuery);
                    log.info("Request过滤修改后：" + newParam);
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
                        CustomFilterRequestParameterGatewayFilterFactory.this);
                for (CustomKeyValue keyValue : config.getKeyValues()) {
                    toStringCreator.append(keyValue.getKey(), keyValue.getValue());
                }
                return toStringCreator.toString();
            }
        };
    }

    @Override
    public String name() {
        return RouteKeyUtils.FILTER_REQUEST_PARAM.val();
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
