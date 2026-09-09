package com.github.ryuunami.momo.gateway.filter;

import com.alibaba.fastjson2.JSON;
import com.github.ryuunami.momo.gateway.config.GatewayConfig;
import com.github.ryuunami.momo.gateway.service.GatewayCacheService;
import com.github.ryuunami.momo.gateway.utils.*;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.PathNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.reactivestreams.Publisher;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.NettyWriteResponseFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.cloud.gateway.filter.factory.GatewayFilterFactory;
import org.springframework.cloud.gateway.filter.factory.rewrite.CachedBodyOutputMessage;
import org.springframework.cloud.gateway.filter.factory.rewrite.MessageBodyDecoder;
import org.springframework.cloud.gateway.filter.factory.rewrite.MessageBodyEncoder;
import org.springframework.cloud.gateway.filter.factory.rewrite.RewriteFunction;
import org.springframework.cloud.gateway.support.BodyInserterContext;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.codec.HttpMessageReader;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.http.server.reactive.ServerHttpResponseDecorator;
import org.springframework.web.reactive.function.BodyInserter;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.util.function.Tuple2;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static java.util.function.Function.identity;
import static org.springframework.cloud.gateway.support.GatewayToStringStyler.filterToStringCreator;
import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.ORIGINAL_RESPONSE_CONTENT_TYPE_ATTR;

/**
 * GatewayFilter that filter the request body.
 *
 * @author bo.liu
 * @return
 * @since 2024/1/23 15:09
 */
@Slf4j
public class CustomFilterResponseBodyGatewayFilterFactory
        extends AbstractGatewayFilterFactory<CustomKeyValueConfig> {

    private final Map<String, MessageBodyDecoder> messageBodyDecoders;

    private final Map<String, MessageBodyEncoder> messageBodyEncoders;

    private List<HttpMessageReader<?>> messageReaders;

    private GatewayCacheService gatewayCacheService;

    public CustomFilterResponseBodyGatewayFilterFactory(List<HttpMessageReader<?>> messageReaders,
                                                        Set<MessageBodyDecoder> messageBodyDecoders,
                                                        Set<MessageBodyEncoder> messageBodyEncoders,
                                                        GatewayCacheService gatewayCacheService) {
        super(CustomKeyValueConfig.class);
        this.messageReaders = messageReaders;
        this.messageBodyDecoders = messageBodyDecoders.stream()
                .collect(Collectors.toMap(MessageBodyDecoder::encodingType, identity()));
        this.messageBodyEncoders = messageBodyEncoders.stream()
                .collect(Collectors.toMap(MessageBodyEncoder::encodingType, identity()));
        this.gatewayCacheService = gatewayCacheService;
    }

    @Override
    public GatewayFilter apply(CustomKeyValueConfig config) {
        CustomModifyResponseGatewayFilter gatewayFilter = new CustomModifyResponseGatewayFilter(config);
        gatewayFilter.setFactory(this);
        return gatewayFilter;
    }

    public class CustomModifyResponseGatewayFilter implements GatewayFilter, Ordered {

        private final CustomKeyValueConfig config;

        private GatewayFilterFactory<CustomKeyValueConfig> gatewayFilterFactory;

        public CustomModifyResponseGatewayFilter(CustomKeyValueConfig config) {
            this.config = config;
        }

        @Override
        public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
            // 这里需要判定是否有符合过滤的请求头，并确定使用那个进行过滤，
            // 没有过滤的情况下直接返回，
            // 有过滤的情况下，使用自定义的过滤器进行过滤，并返回修改后的响应
            Tuple2<String, String> filterT2 =
                    RouteUtil.checkHeaderRtnFilter(exchange.getRequest().getHeaders(), config.getKeyValues());
            if (filterT2 != null) {
                return chain.filter(exchange.mutate().response(new CustomModifiedServerHttpResponse(
                        exchange,
                        filterT2.getT1(),
                        filterT2.getT2())).build());
            }
            return chain.filter(exchange);
        }

        @Override
        public int getOrder() {
            return NettyWriteResponseFilter.WRITE_RESPONSE_FILTER_ORDER - 1;
        }

        @Override
        public String toString() {
            Object obj = (this.gatewayFilterFactory != null) ? this.gatewayFilterFactory : this;
            return filterToStringCreator(obj).append("New content type ", "application/json")
                    .append("In class", String.class).append("Out class", String.class).toString();
        }

        public void setFactory(GatewayFilterFactory<CustomKeyValueConfig> gatewayFilterFactory) {
            this.gatewayFilterFactory = gatewayFilterFactory;
        }

    }


    protected class CustomModifiedServerHttpResponse extends ServerHttpResponseDecorator {

        private final ServerWebExchange exchange;

        private final String type;

        private final String path;

        public CustomModifiedServerHttpResponse(ServerWebExchange exchange, String type, String path) {
            super(exchange.getResponse());
            this.exchange = exchange;
            this.type = type;
            this.path = path;
        }

        @SuppressWarnings("unchecked")
        @Override
        public Mono<Void> writeWith(Publisher<? extends DataBuffer> body) {

            Class inClass = String.class;
            Class outClass = String.class;

            RewriteFunction<String, String> f = (exchange, s) -> {
                DocumentContext jsonContext = JsonPath.parse(s);
                // path处理
                // 格式转换：$.store.book
                int index = !path.contains(".") ? 0 : path.lastIndexOf(".");
                String jsonKey;
                String jsonPath;
                if (s.startsWith("[")) { // 数组结构，不在判定路径
                    jsonPath = "$.*";
                    if (index == 0) {
                        jsonKey = path;
                    } else {
                        jsonKey = path.substring(index + 1);
                    }
                } else if (index == 0) {
                    jsonPath = "$.*";
                    jsonKey = path;
                } else {
                    jsonPath = "$." + path.substring(0, index);
                    jsonKey = path.substring(index + 1);
                }
                String token;
                // 换取过令牌
                if (exchange.getAttributes().containsKey(RouteAttribute.TOKEN_USER.val())) {
                    token = exchange.getAttributes().get(RouteAttribute.TOKEN_USER.val()).toString();
                } else {
                    List<String> headerAuths = exchange.getRequest().getHeaders().get("Authorization");
                    token = headerAuths == null || headerAuths.isEmpty() ? "" :
                            headerAuths.getFirst().replace("Bearer ", "").replace("bearer", "");
                }

                JwtCreateInfo jwtCreateInfo = JwtUtils.convertJwt(token);
                try {
                    List<Map<String, String>> read = jsonContext.read(jsonPath, List.class);
                    Mono<Set<String>> relations = gatewayCacheService.getFilterFromCache(
                            type, jwtCreateInfo.getOrgId());
                    return relations.flatMap(filterKeyList -> {
                        List<Map<String, String>> filterList = read.stream().filter(
                                map -> !map.containsKey(jsonKey) || filterKeyList.contains(map.getOrDefault(jsonKey, "NONE"))
                        ).collect(Collectors.toList());
                        String result = "[]";
                        if (!"$.*".equals(jsonPath)) {
                            // 取得的时候是按数组取得的，set时不要加上数组通配符，否则会在每个数组中赋值
                            jsonContext.set(jsonPath.replace("[*]", ""), filterList);
                            result = jsonContext.jsonString();
                        } else {
                            result = JSON.toJSONString(filterList);
                        }

//                        log.info("ResponseBody修改前：" + s);
//                        log.info("ResponseBody修改后：" + result);
                        return Mono.just(result);

                    }).defaultIfEmpty(s);
                } catch (PathNotFoundException e) {
                    return Mono.just(s);
                }
            };

            String originalResponseContentType = exchange.getAttribute(ORIGINAL_RESPONSE_CONTENT_TYPE_ATTR);
            HttpHeaders httpHeaders = new HttpHeaders();
            // explicitly add it in this way instead of
            // 'httpHeaders.setContentType(originalResponseContentType)'
            // this will prevent exception in case of using non-standard media
            // types like "Content-Type: image"
            httpHeaders.add(HttpHeaders.CONTENT_TYPE, originalResponseContentType);

            ClientResponse clientResponse = prepareClientResponse(body, httpHeaders);

            // TODO: flux or mono
            Mono modifiedBody = extractBody(exchange, clientResponse, inClass)
                    .flatMap(originalBody -> f.apply(exchange, originalBody.toString()))
                    .switchIfEmpty(Mono.defer(() -> (Mono) f.apply(exchange, null)));
            BodyInserter bodyInserter = BodyInserters.fromPublisher(modifiedBody, outClass);
            CachedBodyOutputMessage outputMessage = new CachedBodyOutputMessage(exchange,
                    exchange.getResponse().getHeaders());
            return bodyInserter.insert(outputMessage, new BodyInserterContext()).then(Mono.defer(() -> {
                Mono<DataBuffer> messageBody = writeBody(getDelegate(), outputMessage, outClass);
                HttpHeaders headers = getDelegate().getHeaders();
                if (!headers.containsHeader(HttpHeaders.TRANSFER_ENCODING)
                        || headers.containsHeader(HttpHeaders.CONTENT_LENGTH)) {
                    messageBody = messageBody.doOnNext(data -> headers.setContentLength(data.readableByteCount()));
                }
                // TODO: fail if isStreamingMediaType?
                return getDelegate().writeWith(messageBody);
            }));
        }

        @Override
        public Mono<Void> writeAndFlushWith(Publisher<? extends Publisher<? extends DataBuffer>> body) {
            return writeWith(Flux.from(body).flatMapSequential(p -> p));
        }

        private ClientResponse prepareClientResponse(Publisher<? extends DataBuffer> body, HttpHeaders httpHeaders) {
            ClientResponse.Builder builder;
            builder = ClientResponse.create(exchange.getResponse().getStatusCode(), messageReaders);
            return builder.headers(headers -> headers.putAll(httpHeaders)).body(Flux.from(body)).build();
        }

        private <T> Mono<T> extractBody(ServerWebExchange exchange, ClientResponse clientResponse, Class<T> inClass) {
            // if inClass is byte[] then just return body, otherwise check if
            // decoding required
            if (byte[].class.isAssignableFrom(inClass)) {
                return clientResponse.bodyToMono(inClass);
            }

            List<String> encodingHeaders = exchange.getResponse().getHeaders().getOrEmpty(HttpHeaders.CONTENT_ENCODING);
            for (String encoding : encodingHeaders) {
                MessageBodyDecoder decoder = messageBodyDecoders.get(encoding);
                if (decoder != null) {
                    return clientResponse.bodyToMono(byte[].class).publishOn(Schedulers.parallel()).map(decoder::decode)
                            .map(bytes -> exchange.getResponse().bufferFactory().wrap(bytes))
                            .map(buffer -> prepareClientResponse(Mono.just(buffer),
                                    exchange.getResponse().getHeaders()))
                            .flatMap(response -> response.bodyToMono(inClass));
                }
            }
// error
            return clientResponse.bodyToMono(inClass);
        }

        private Mono<DataBuffer> writeBody(ServerHttpResponse httpResponse, CachedBodyOutputMessage message,
                                           Class<?> outClass) {
            Mono<DataBuffer> response = DataBufferUtils.join(message.getBody());
            if (byte[].class.isAssignableFrom(outClass)) {
                return response;
            }

            List<String> encodingHeaders = httpResponse.getHeaders().getOrEmpty(HttpHeaders.CONTENT_ENCODING);
            for (String encoding : encodingHeaders) {
                MessageBodyEncoder encoder = messageBodyEncoders.get(encoding);
                if (encoder != null) {
                    DataBufferFactory dataBufferFactory = httpResponse.bufferFactory();
                    response = response.publishOn(Schedulers.parallel()).map(buffer -> {
                        byte[] encodedResponse = encoder.encode(buffer);
                        DataBufferUtils.release(buffer);
                        return encodedResponse;
                    }).map(dataBufferFactory::wrap);
                    break;
                }
            }

            return response;
        }

    }


    @Override
    public String name() {
        return RouteKeyUtils.FILTER_RESPONSE_BODY.val();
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
