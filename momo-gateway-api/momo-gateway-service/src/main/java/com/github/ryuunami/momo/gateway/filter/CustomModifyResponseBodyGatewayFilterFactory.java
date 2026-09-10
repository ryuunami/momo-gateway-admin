package com.github.ryuunami.momo.gateway.filter;

import com.github.ryuunami.momo.gateway.service.GatewayCacheService;
import com.github.ryuunami.momo.gateway.utils.CustomKeyValueConfig;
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
import com.github.ryuunami.momo.gateway.utils.RouteKeyUtils;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.function.Function.identity;
import static org.springframework.cloud.gateway.support.GatewayToStringStyler.filterToStringCreator;
import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.ORIGINAL_RESPONSE_CONTENT_TYPE_ATTR;

/**
 * GatewayFilter that modifies the request body.
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/9/14 18:32
 */
@Slf4j
public class CustomModifyResponseBodyGatewayFilterFactory
        extends AbstractGatewayFilterFactory<CustomKeyValueConfig> {

    private final Map<String, MessageBodyDecoder> messageBodyDecoders;

    private final Map<String, MessageBodyEncoder> messageBodyEncoders;

    private final List<HttpMessageReader<?>> messageReaders;

    private final GatewayCacheService gatewayCacheService;

    public CustomModifyResponseBodyGatewayFilterFactory(List<HttpMessageReader<?>> messageReaders,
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
            return chain.filter(exchange.mutate().response(new CustomModifiedServerHttpResponse(exchange, config)).build());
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

        private final CustomKeyValueConfig config;

        public CustomModifiedServerHttpResponse(ServerWebExchange exchange, CustomKeyValueConfig config) {
            super(exchange.getResponse());
            this.exchange = exchange;
            this.config = config;
        }

        @SuppressWarnings("unchecked")
        @Override
        public Mono<Void> writeWith(Publisher<? extends DataBuffer> body) {

            Class inClass = String.class;
            Class outClass = String.class;
            RewriteFunction<String, String> f = (exchange, s) -> {
                DocumentContext jsonContext = JsonPath.parse(s);
                Mono<List<Map<String, String>>> valueConvert = Flux.fromIterable(Arrays.asList(config.getKeyValues())).flatMap(keyValue -> {
                    // key:  PS:BusinessId  value：$.psId
                    String key = keyValue.getKey();
                    String type = key.split(":")[0];
                    String businessId = key.split(":")[1];
                    String path = keyValue.getValue();
                    Object read = null;
                    try {
                        read = jsonContext.read(path);
                    } catch (PathNotFoundException e) {
                        log.warn("未找到路径" + s + "，path:" + path);
                    }

                    String originValue = "none";
                    if (read == null) {
                        return Mono.just(Map.of("path", path, "value", "NONE"));
                    } else if (read instanceof ArrayList) {
                        ArrayList<String> originList = (ArrayList) read;
                        if (originList != null && !originList.isEmpty()) {
                            originValue = originList.get(0);
                        }
                    } else {
                        originValue = read.toString();
                    }
                    return gatewayCacheService.getConvertFromCache(
                                    type, originValue)
                            .flatMap(value -> Mono.just(Map.of("path", path, "value", value)))
                            .switchIfEmpty(Mono.defer(() -> Mono.just(Map.of("path", path, "value", "NONE"))));
                }).collectList();
                return valueConvert.flatMap(convertList -> {
                    for (Map<String, String> kv : convertList) {
                        if (kv.get("value") != null && !"NONE".equals(kv.get("value"))) {
                            jsonContext.set("$." + kv.get("path"), kv.get("value"));
                        }
                    }
                    log.info("ResponseBody修改前：" + s);
                    log.info("ResponseBody修改后：" + jsonContext.jsonString());
                    return Mono.just(jsonContext.jsonString());
                });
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
        return RouteKeyUtils.MODIFY_RESPONSE_BODY.val();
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
