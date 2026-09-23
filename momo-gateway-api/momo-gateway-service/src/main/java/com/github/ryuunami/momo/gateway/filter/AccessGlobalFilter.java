package com.github.ryuunami.momo.gateway.filter;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.github.ryuunami.momo.gateway.utils.JwtCreateInfo;
import com.github.ryuunami.momo.gateway.utils.JwtUtils;
import com.github.ryuunami.momo.gateway.utils.RouteAttribute;
import com.github.ryuunami.momo.gateway.vo.AccessLogVo;
import io.netty.buffer.EmptyByteBuf;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.reactivestreams.Publisher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.NettyWriteResponseFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.core.io.buffer.NettyDataBufferFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.http.server.reactive.ServerHttpResponseDecorator;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR;

/**
 * 网关访问日志拦截记录
 *
 * @author ryuunami
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AccessGlobalFilter implements GlobalFilter, Ordered {

    @Value("${gateway.access-log-filter:false}")
    private boolean accessLogFilter;
    @Value("${gateway.access-log-rtn-log-max-length:1024}")
    private int rtnLogMaxLength;
    @Value("${gateway.anonymous-user-header:X-ACCESS}")
    private String anonymousUserHeader;

    private static final Set<String> BODY_METHODS = Set.of("POST", "PUT", "PATCH");


    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (!accessLogFilter) {
            return chain.filter(exchange);
        }
        ServerHttpRequest request = exchange.getRequest();
        MediaType contentType = request.getHeaders().getContentType();
        HttpHeaders headers = request.getHeaders();
        List<String> tokenList = headers.get(HttpHeaders.AUTHORIZATION);
        boolean hasAuth = tokenList != null
                && !tokenList.isEmpty()
                && tokenList.stream().anyMatch(x -> x.toLowerCase().startsWith("bearer ") && x.length() > 40);
        boolean isGetDelete = request.getMethod().name().equalsIgnoreCase("get")
                || request.getMethod().name().equalsIgnoreCase("delete");
        boolean jsonRequest = Objects.nonNull(contentType) &&
                contentType.toString().contains(MediaType.APPLICATION_JSON_VALUE)
                && BODY_METHODS.contains(request.getMethod().name().toUpperCase());
        // 匿名用户访问需求
        List<String> accessList = headers.get(anonymousUserHeader);
        boolean isAnonymous = accessList != null && !accessList.isEmpty();
        // 有用户或者明确是匿名用户的情况
        if ((hasAuth || isAnonymous) && (isGetDelete || jsonRequest)) {
            // 响应体长度取得与响应体截取装饰器
            ServerHttpResponseDecorator decoratedResponse = new ServerHttpResponseDecorator(exchange.getResponse()) {
                @Override
                public Mono<Void> writeWith(Publisher<? extends DataBuffer> body) {
                    if (body instanceof Flux) {
                        Flux<? extends DataBuffer> fluxBody = (Flux<? extends DataBuffer>) body;
                        return super.writeWith(fluxBody.map(dataBuffer -> {
                            int currentChunkSize = dataBuffer.readableByteCount();

                            // 1. 记录并累加响应体总长度
                            Object lenObj = exchange.getAttributes().get(RouteAttribute.RTN_LENGTH.val());
                            int totalLen = (lenObj != null ? Integer.parseInt(lenObj.toString()) : 0) + currentChunkSize;
                            exchange.getAttributes().put(RouteAttribute.RTN_LENGTH.val(), totalLen);

                            // 2. 截取并记录响应体内容（限制1KB以内），仅对 POST 请求处理，且按需读取避免大 Chunk 内存浪费
                            String contentEncoding = exchange.getResponse().getHeaders().getFirst(HttpHeaders.CONTENT_ENCODING);
                            boolean isCompressed = "gzip".equalsIgnoreCase(contentEncoding);
                            if (!isCompressed && "POST".equalsIgnoreCase(request.getMethod().name())) {
                                Object bodyObj = exchange.getAttributes().get(RouteAttribute.RTN_BODY.val());
                                String existingBody = bodyObj != null ? bodyObj.toString() : "";

                                if (existingBody.length() < rtnLogMaxLength) {
                                    int readLen = Math.min(currentChunkSize, rtnLogMaxLength - existingBody.length());
                                    byte[] content = new byte[readLen];
                                    dataBuffer.asByteBuffer().get(content, 0, readLen);
                                    String chunkStr = new String(content, StandardCharsets.UTF_8);
                                    String newBody = existingBody + chunkStr;
                                    if (newBody.length() > rtnLogMaxLength) {
                                        newBody = newBody.substring(0, rtnLogMaxLength);
                                    }
                                    exchange.getAttributes().put(RouteAttribute.RTN_BODY.val(), newBody);
                                }
                            }
                            return dataBuffer;
                        }));
                    }
                    return super.writeWith(body);
                }

                @Override
                public Mono<Void> writeAndFlushWith(Publisher<? extends Publisher<? extends DataBuffer>> body) {
                    return writeWith(Flux.from(body).flatMapSequential(p -> p));
                }
            };

            if (jsonRequest) {
                // 有请求体（POST/PUT/PATCH JSON）：缓存请求体并记录日志
                return cacheRequestBody(exchange, (serverHttpRequest) ->
                        chain.filter(exchange.mutate()
                                .request(serverHttpRequest)
                                .response(decoratedResponse)
                                .build())
                ).doFinally(signalType -> {
                    try {
                        logRequest(exchange, null);
                    } catch (Exception e) {
                        log.warn("#0001：网关token参数解析错误: {}", e.getMessage());
                    }
                });
            } else {
                // 无请求体（GET/DELETE）：无需执行 cacheRequestBody，避免无谓开销
                exchange.getAttributes().put(RouteAttribute.START_TIME.val(), System.currentTimeMillis());
                return chain.filter(exchange.mutate()
                                .response(decoratedResponse)
                                .build())
                        .doFinally(signalType -> {
                            try {
                                logRequest(exchange, null);
                            } catch (Exception e) {
                                log.warn("#0001：网关token参数解析错误: {}", e.getMessage());
                            }
                        });
            }
        } else if (request.getPath().value().startsWith("/auth/oauth2/token")) {
            // 登录请求处理
            exchange.getAttributes().put(RouteAttribute.START_TIME.val(), System.currentTimeMillis());
            ServerHttpResponseDecorator decoratedResponse = new ServerHttpResponseDecorator(exchange.getResponse()) {
                @Override
                public Mono<Void> writeWith(Publisher<? extends DataBuffer> body) {
                    if (body instanceof Flux) {
                        Flux<? extends DataBuffer> fluxBody = (Flux<? extends DataBuffer>) body;
                        return super.writeWith(fluxBody.map(dataBuffer -> {
                                    byte[] content = new byte[dataBuffer.readableByteCount()];
                                    dataBuffer.read(content);
                                    DataBufferUtils.release(dataBuffer);
                                    String s = new String(content, StandardCharsets.UTF_8);
                                    exchange.getAttributes().put(RouteAttribute.RTN_BODY.val(),
                                            exchange.getAttributes().containsKey(RouteAttribute.RTN_BODY.val()) ?
                                                    exchange.getAttributes().get(RouteAttribute.RTN_BODY.val()).toString() + s : s);
                                    DataBufferFactory bufferFactory = exchange.getResponse().bufferFactory();
                                    return bufferFactory.wrap(content);
                                })
                        );
                    }
                    return super.writeWith(body);
                }

                @Override
                public Mono<Void> writeAndFlushWith(Publisher<? extends Publisher<? extends DataBuffer>> body) {
                    return writeWith(Flux.from(body).flatMapSequential(p -> p));
                }
            };
            return chain.filter(exchange.mutate()
                            .response(decoratedResponse)
                            .build())
                    .doFinally(signalType -> {
                        String rtnBody = exchange.getAttribute(RouteAttribute.RTN_BODY.val());
                        if (StringUtils.isNotBlank(rtnBody)) {
                            try {
                                JSONObject jsonObject = JSON.parseObject(rtnBody);
                                if (jsonObject != null && jsonObject.containsKey("access_token")) {
                                    String accessToken = jsonObject.getString("access_token");
                                    logRequest(exchange, accessToken);
                                }
                            } catch (Exception e) {
                                log.warn("#0002：网关登录token参数解析错误: {}", e.getMessage());
                            }
                        }
                    });
        }
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return NettyWriteResponseFilter.WRITE_RESPONSE_FILTER_ORDER - 1;
    }

    private Mono<Void> cacheRequestBody(ServerWebExchange exchange,
                                        Function<ServerHttpRequest, Mono<Void>> function) {
        ServerHttpResponse response = exchange.getResponse();
        NettyDataBufferFactory factory = (NettyDataBufferFactory) response.bufferFactory();
        // Join all the DataBuffers so we have a single DataBuffer for the body
        return DataBufferUtils.join(exchange.getRequest().getBody())
                .defaultIfEmpty(factory.wrap(new EmptyByteBuf(factory.getByteBufAllocator())))
                .flatMap((dataBuffer) -> {
                    byte[] bytes = new byte[dataBuffer.readableByteCount()];
                    dataBuffer.read(bytes);
                    DataBufferUtils.release(dataBuffer); // 必须释放，防止直接内存泄漏

                    String bodyString = new String(bytes, StandardCharsets.UTF_8);
                    // 100K以上截取，防止内存溢出
                    // 记录后续过滤器需要取得的信息
                    exchange.getAttributes().put(RouteAttribute.START_TIME.val(), System.currentTimeMillis());
                    exchange.getAttributes().put(RouteAttribute.BODY_JSON.val(),
                            bodyString.length() > 102400 ? bodyString.substring(0, 102400) : bodyString);
                    // body数据被拿出来了，需要加上以下代码
                    Flux<DataBuffer> cachedFlux = Flux.defer(() -> {
                        DataBuffer buffer = exchange.getResponse().bufferFactory()
                                .wrap(bytes);
                        return Mono.just(buffer);
                    });

                    ServerHttpRequest mutatedRequest = new ServerHttpRequestDecorator(
                            exchange.getRequest()) {
                        @Override
                        public Flux<DataBuffer> getBody() {
                            return cachedFlux;
                        }
                    };

                    return function.apply(mutatedRequest);
                });
    }

    private void logRequest(ServerWebExchange exchange, String loginToken) {
        ServerHttpResponse response = exchange.getResponse();
        ServerHttpRequest request = exchange.getRequest();
        // Exchange携带，响应时长计算
        Long startTime = exchange.getAttribute(RouteAttribute.START_TIME.val());
        Long executeTime = 0L;
        if (startTime != null) {
            executeTime = System.currentTimeMillis() - startTime;
        }
        // token 取得
        // 用户请求原始token
        String userToken = "";
        // 系统生成的token
        String createToken = "";
        JwtCreateInfo jwtCreateInfo;
        if (loginToken == null) {
            if (exchange.getAttributes().containsKey(RouteAttribute.TOKEN_USER.val())) {
                userToken = exchange.getAttributes().get(RouteAttribute.TOKEN_USER.val()).toString();
            } else {
                List<String> tokenList = request.getHeaders().get(HttpHeaders.AUTHORIZATION);
                if (tokenList == null || tokenList.isEmpty()) {
                    // 匿名访问用户
                    userToken = "";
                } else {
                    String bearer = tokenList.stream().filter(v -> v.toLowerCase().startsWith("bearer ") && v.length() > 40)
                            .findFirst().orElse(null);
                    // 未被替换过，或被无权限的赋予的全局权限，token从header中取得
                    userToken = bearer != null ? bearer.substring(7) : null;
                }
            }
            if (exchange.getAttributes().containsKey(RouteAttribute.TOKEN_CREATE.val())) {
                createToken = exchange.getAttributes().get(RouteAttribute.TOKEN_CREATE.val()).toString();
            }
        } else {
            userToken = loginToken;
        }

        if (StringUtils.isBlank(userToken)) {
            if (StringUtils.isBlank(createToken)) {
                return;
            }
            jwtCreateInfo = JwtUtils.convertJwt(createToken);
        } else {
            jwtCreateInfo = JwtUtils.convertJwt(userToken);
        }

        Route route = exchange.getAttribute(GATEWAY_ROUTE_ATTR);
        String serverAddress = "";
        if (route != null && route.getUri() != null) {
            int port = route.getUri().getPort();
            serverAddress = route.getUri().getHost() + (port > 0 ? ":" + port : "");
        }

        List<String> remoteIps = request.getHeaders().get("x-forwarded-for");
        String remoteIp;
        if (remoteIps != null && !remoteIps.isEmpty()) {
            remoteIp = remoteIps.get(0);
        } else {
            remoteIp = request.getRemoteAddress() == null ? "" : request.getRemoteAddress().toString();
        }
        List<String> userAgentList = request.getHeaders().get("User-Agent");
        String userAgent = "";
        if (userAgentList != null && !userAgentList.isEmpty()) {
            userAgent = String.join(",", userAgentList);
        }
        AccessLogVo accessLog = AccessLogVo.builder()
                .dataTime(startTime)
                .userId(jwtCreateInfo.getUserId())
                .userName(jwtCreateInfo.getUserName())
                .loginId(jwtCreateInfo.getLoginId())
                .orgId(jwtCreateInfo.getOrgId())
                .orgCode(jwtCreateInfo.getOrgCode())
                .orgName(jwtCreateInfo.getOrgName())
                .roles(jwtCreateInfo.getRoles())
                .clientId(jwtCreateInfo.getClientId())
                .serverAddress(serverAddress)
                .serverAddressOrigin(exchange.getAttribute(RouteAttribute.SERVER_ORIGIN.val()))
                .path(request.getPath().value())
                .method(request.getMethod().name().toUpperCase())
                .ip(remoteIp)
                .userAgent(userAgent)
                .token(userToken)
                .code(response.getStatusCode() == null ? 0 : response.getStatusCode().value())
                .time(executeTime)
                .params(request.getURI().getRawQuery() == null ? "" : request.getURI().getRawQuery())
                .rtnLength(exchange.getAttribute(RouteAttribute.RTN_LENGTH.val()))
                .rtnBody(exchange.getAttribute(RouteAttribute.RTN_BODY.val()))
                .body(exchange.getAttribute(RouteAttribute.BODY_JSON.val()))
                .tokenReplace(createToken)
                .headerModify(exchange.getAttribute(RouteAttribute.HEADER_MODIFY.val()))
                .pathModify(exchange.getAttribute(RouteAttribute.PATH_MODIFY.val()))
                .paramModify(exchange.getAttribute(RouteAttribute.PARAM_MODIFY.val()))
                .bodyModify(exchange.getAttribute(RouteAttribute.BODY_MODIFY.val()))
                .isLogin(loginToken != null)
                .build();
        log.info("{}", JSON.toJSONString(accessLog));
    }
}
