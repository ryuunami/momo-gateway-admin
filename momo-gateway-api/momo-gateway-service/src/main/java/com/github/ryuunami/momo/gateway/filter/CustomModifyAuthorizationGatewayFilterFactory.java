package com.github.ryuunami.momo.gateway.filter;

import com.github.ryuunami.momo.gateway.utils.CustomKeyValueConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.style.ToStringCreator;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.springframework.cloud.gateway.support.GatewayToStringStyler.filterToStringCreator;

/**
 * 权限转换过滤器
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/9/28 9:57
 */
@Slf4j
public class CustomModifyAuthorizationGatewayFilterFactory extends AbstractGatewayFilterFactory<CustomKeyValueConfig> {

    private ReactiveStringRedisTemplate reactiveStringRedisTemplate;

    private AuthorityService authorityService;

    public CustomModifyAuthorizationGatewayFilterFactory(ReactiveStringRedisTemplate reactiveStringRedisTemplate, AuthorityService authorityService) {
        this.reactiveStringRedisTemplate = reactiveStringRedisTemplate;
        this.authorityService = authorityService;
    }

    @Override
    public GatewayFilter apply(CustomKeyValueConfig config) {
        return new GatewayFilter() {
            @Override
            public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
                // 取得配置
                Map<String, String> paramMap = Arrays.stream(config.getKeyValues())
                        .collect(Collectors.toMap(CustomKeyValue::getKey, CustomKeyValue::getValue, (k1, k2) -> k1));
                if (!paramMap.containsKey("mode")) {
                    return chain.filter(exchange);
                }
                // 权限类型，key： mode:01业务系统级别，02用户级别，03固定值
                // 值，key：token:accessToken
                // 值，key：businessId:业务系统ID
                // 值，key：userId:本系统userId
                // 固定值处理：直接替换请求头的Authorization
                // 业务系统级别：访问redis，取得token，redis没有则访问远程接口取得
                //     Redis的key，EX:TOKEN:businessId
                //     Redis中不存在或token过期则从远程接口调用，传递businessId
                // 用户级别：访问redis，取得token，redis没有则访问远程接口取得
                //     从token中解析出用户ID
                //     Redis的key，EX:TOKEN:businessId:userId
                //     Redis中不存在或token过期则从远程接口调用，传递businessId,userId
                String mode = paramMap.get("mode");
                List<String> headerAuths = exchange.getRequest().getHeaders().get("Authorization");
                final String originToken = headerAuths == null || headerAuths.isEmpty() ? "" :
                        headerAuths.getFirst().replace("Bearer ", "").replace("bearer", "").trim();
                String allowUnauthorized = paramMap.getOrDefault("unauthorized", "0");
                // 允许未授权处理，0：不允许未授权访问，直接返回，1：允许未授权访问，换取令牌
                if ("0".equals(allowUnauthorized) && !StringUtils.hasText(originToken)) {
                    return chain.filter(exchange);
                }
                if ("01".equals(mode)) { // 系统级别权限
                    String businessId = paramMap.getOrDefault("businessId", "");
                    return getTokenFromRedis(businessId, null)
                            .flatMap(redisToken -> {
                                if (JwtUtils.verifyToken(redisToken)) { // token 有效
                                    return Mono.just(redisToken);
                                } else { // token 无效
                                    return getBusinessTokenFromDb(businessId, null, originToken);
                                }
                            }).switchIfEmpty( // 无token缓存
                                    Mono.defer(() -> getBusinessTokenFromDb(businessId, null, originToken))
                            ).flatMap(newToken -> {
                                ServerHttpRequest request = changeRequestHead(exchange, originToken, newToken);
                                return chain.filter(exchange.mutate().request(request).build());
                            });
                } else if ("02".equals(mode)) { // 用户级别权限，需要处理用户级别取得不了，转用系统级别取得，取得方式封装
                    String businessId = paramMap.getOrDefault("businessId", "");
                    String userId = JwtUtils.convertJwt(originToken).getUserId();
                    return getTokenFromRedis(businessId, userId)
                            .flatMap(redisToken -> {
                                if (JwtUtils.verifyToken(redisToken)) { // token 有效
                                    return Mono.just(redisToken);
                                } else { // token 无效
                                    return getBusinessTokenFromDb(businessId, userId, originToken);
                                }
                            }).switchIfEmpty(
                                    Mono.defer(() -> getBusinessTokenFromDb(businessId, userId, originToken))
                            ).flatMap(newToken -> {
                                ServerHttpRequest request = changeRequestHead(exchange, originToken, newToken);
                                return chain.filter(exchange.mutate().request(request).build());
                            });
                } else if ("03".equals(mode)) {  // 系统级别固定权限
                    String token = paramMap.getOrDefault("token", "");
                    ServerHttpRequest request = changeRequestHead(exchange, originToken, token);
                    return chain.filter(exchange.mutate().request(request).build());
                } else {
                    return chain.filter(exchange);
                }
            }

            @Override
            public String toString() {
                ToStringCreator toStringCreator = filterToStringCreator(
                        CustomModifyAuthorizationGatewayFilterFactory.this);
                for (CustomKeyValue keyValue : config.getKeyValues()) {
                    toStringCreator.append(keyValue.getKey(), keyValue.getValue());
                }
                return toStringCreator.toString();
            }
        };
    }

    private ServerHttpRequest changeRequestHead(ServerWebExchange exchange, String originToken, String token) {
        if(StringUtils.hasText(originToken)){
            exchange.getAttributes().put(ExchangeAttribute.TOKEN_USER.val(), originToken);
        }
        exchange.getAttributes().put(ExchangeAttribute.TOKEN_CREATE.val(), token);
//        log.info("token替换，替换前：{}", originToken);
//        log.info("token替换，替换后：{}", token);
        return exchange.getRequest().mutate()
                .headers(httpHeaders -> {
                    httpHeaders.remove("Authorization");
                    httpHeaders.remove("authorization");
                    httpHeaders.add("Authorization", token.startsWith("Bearer") ? token : "Bearer " + token);
                }).build();
    }

    private Mono<String> getTokenFromRedis(String businessId, String userId) {
        String redisKey;
        if (!StringUtils.hasText(userId)) {
            redisKey = RedisKeyUtils.TOKENS.val() + businessId;
        } else {
            redisKey = RedisKeyUtils.TOKENS.val() + businessId + ":" + userId;
        }
        return reactiveStringRedisTemplate.opsForValue().get(redisKey);
    }

    private Mono<String> getBusinessTokenFromDb(String businessId, String userId, String originToken) {
        String redisKey;
        if (!StringUtils.hasText(userId)) {
            redisKey = RedisKeyUtils.TOKENS.val() + businessId;
            return authorityService.exchangeToken(businessId, originToken).flatMap(
                    newToken -> reactiveStringRedisTemplate.opsForValue().set(redisKey, newToken, Duration.of(RedisCacheTimeUtils.TOKEN_CACHE_HOUR.val(), ChronoUnit.HOURS))
                            .flatMap(__ -> Mono.just(newToken))
            );
        } else {
            redisKey = RedisKeyUtils.TOKENS.val() + businessId + ":" + userId;
            return authorityService.exchangeUserToken(businessId, userId, originToken).flatMap(
                    newToken -> reactiveStringRedisTemplate.opsForValue().set(redisKey, newToken, Duration.of(RedisCacheTimeUtils.TOKEN_CACHE_HOUR.val(), ChronoUnit.HOURS))
                            .flatMap(__ -> Mono.just(newToken))
            ).switchIfEmpty( // 用户级别不能取得，取得系统级别，但需写入用户级别的缓存，否则该用户每次访问都会从数据库中取得
                    Mono.defer(() -> getBusinessTokenFromDb(businessId, null, originToken)
                            .flatMap(businessToken -> reactiveStringRedisTemplate.opsForValue().set(redisKey, businessToken, Duration.of(RedisCacheTimeUtils.TOKEN_CACHE_HOUR.val(), ChronoUnit.HOURS))
                                    .flatMap(__ -> Mono.just(businessToken))
                            )
                    )
            );
        }
    }


    @Override
    public String name() {
        return RouteKeyUtils.MODIFY_AUTHORIZATION.val();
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
