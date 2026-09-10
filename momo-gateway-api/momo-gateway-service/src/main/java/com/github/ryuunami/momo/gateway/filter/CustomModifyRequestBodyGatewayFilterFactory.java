package com.github.ryuunami.momo.gateway.filter;

import com.github.ryuunami.momo.gateway.service.GatewayCacheService;
import com.github.ryuunami.momo.gateway.utils.*;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.cloud.gateway.filter.factory.rewrite.CachedBodyOutputMessage;
import org.springframework.cloud.gateway.support.BodyInserterContext;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.style.ToStringCreator;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;
import org.springframework.web.reactive.function.BodyInserter;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.HandlerStrategies;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static org.springframework.cloud.gateway.support.GatewayToStringStyler.filterToStringCreator;

/**
 * GatewayFilter that modifies the request body.
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/9/14 18:32
 */
@Slf4j
public class CustomModifyRequestBodyGatewayFilterFactory
        extends AbstractGatewayFilterFactory<CustomKeyValueConfig> {

    private final GatewayCacheService gatewayCacheService;

    public CustomModifyRequestBodyGatewayFilterFactory(GatewayCacheService gatewayCacheService) {
        super(CustomKeyValueConfig.class);
        this.gatewayCacheService = gatewayCacheService;
    }

    @Override
    public GatewayFilter apply(CustomKeyValueConfig config) {
        return new GatewayFilter() {
            @Override
            public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
                ServerRequest serverRequest = ServerRequest.create(exchange, HandlerStrategies.withDefaults().messageReaders());

                Mono<String> modifiedBody = serverRequest.bodyToMono(String.class)
                        .flatMap(s -> {
                            DocumentContext jsonContext = JsonPath.parse(s);
                            Mono<List<Map<String, String>>> valueConvert = Flux.fromIterable(Arrays.asList(config.getKeyValues())).flatMap(keyValue -> {
                                // key: PS:BusinessId  value：$.psId
                                String key = keyValue.getKey();
                                String type = key.split(":")[0];
                                String path = keyValue.getValue();
                                String originValue = jsonContext.read(path).toString();
                                return gatewayCacheService.getConvertFromCache(type, originValue)
                                        .flatMap(value -> Mono.just(Map.of("path", path, "value", value)))
                                        .switchIfEmpty(Mono.defer(() -> Mono.just(Map.of("path", path, "value", "NONE")))); // 取得不到数据，不修改
                            }).collectList();
                            return valueConvert.flatMap(convertList -> {
                                for (Map<String, String> kv : convertList) {
                                    if (!"NONE".equals(kv.get("value"))) {
                                        jsonContext.set("$." + kv.get("path"), kv.get("value"));
                                    }
                                }
                                String newBody = jsonContext.jsonString();
                                exchange.getAttributes().put(RouteAttribute.BODY_MODIFY.val(), newBody);
                                log.info("RequestBody修改前：" + s);
                                log.info("RequestBody修改后：" + newBody);
                                return Mono.just(newBody);
                            });
                        }).switchIfEmpty(Mono.defer(Mono::never));

                BodyInserter bodyInserter = BodyInserters.fromPublisher(modifiedBody, String.class);
                HttpHeaders headers = new HttpHeaders();
                headers.putAll(exchange.getRequest().getHeaders());

                // the new content type will be computed by bodyInserter
                // and then set in the request decorator
                headers.remove(HttpHeaders.CONTENT_LENGTH);

                // if the body is changing content types, set it here, to the bodyInserter
                // will know about it

                CachedBodyOutputMessage outputMessage = new CachedBodyOutputMessage(exchange, headers);
                return bodyInserter.insert(outputMessage, new BodyInserterContext())
                        // .log("modify_request", Level.INFO)
                        .then(Mono.defer(() -> {
                            ServerHttpRequest decorator = decorate(exchange, headers, outputMessage);
                            return chain.filter(exchange.mutate().request(decorator).build());
                        })).onErrorResume((Function<Throwable, Mono<Void>>) throwable -> release(exchange,
                                outputMessage, throwable));
            }

            protected Mono<Void> release(ServerWebExchange exchange, CachedBodyOutputMessage outputMessage,
                                         Throwable throwable) {
//                if (outputMessage.isCached()) {
//                    return outputMessage.getBody().map(DataBufferUtils::release).then(Mono.error(throwable));
//                }
                return Mono.error(throwable);
            }

            ServerHttpRequestDecorator decorate(ServerWebExchange exchange, HttpHeaders headers,
                                                CachedBodyOutputMessage outputMessage) {
                return new ServerHttpRequestDecorator(exchange.getRequest()) {
                    @Override
                    public HttpHeaders getHeaders() {
                        long contentLength = headers.getContentLength();
                        HttpHeaders httpHeaders = new HttpHeaders();
                        httpHeaders.putAll(headers);
                        if (contentLength > 0) {
                            httpHeaders.setContentLength(contentLength);
                        } else {
                            // TODO: this causes a 'HTTP/1.1 411 Length Required' // on
                            // httpbin.org
                            httpHeaders.set(HttpHeaders.TRANSFER_ENCODING, "chunked");
                        }
                        return httpHeaders;
                    }

                    @Override
                    public Flux<DataBuffer> getBody() {
                        return outputMessage.getBody();
                    }
                };
            }

            @Override
            public String toString() {
                ToStringCreator toStringCreator = filterToStringCreator(
                        CustomModifyRequestBodyGatewayFilterFactory.this);
                for (CustomKeyValue keyValue : config.getKeyValues()) {
                    toStringCreator.append(keyValue.getKey(), keyValue.getValue());
                }
                return toStringCreator.toString();
            }
        };
    }

    @Override
    public String name() {
        return RouteKeyUtils.MODIFY_REQUEST_BODY.val();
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
