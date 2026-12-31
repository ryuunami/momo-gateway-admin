package com.github.ryuunami.momo.gateway.filter.limit;

import com.github.ryuunami.momo.gateway.utils.JwtCreateInfo;
import com.github.ryuunami.momo.gateway.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.util.CollectionUtils;
import reactor.core.publisher.Mono;

import java.util.*;

/**
 * 限流方式
 *
 * @author ryuunami
 * @version 1.0
 * @date 2022/11/20 16:13
 */
@Configuration
@Slf4j
public class RateLimiterConfig {

    // 限流解释器列表，注意维护，否则不会生效
    public static final Set<String> RESOLVER_SET = new HashSet<>(
            Arrays.asList(
                    "globalResolver",
                    "remoteIpResolver",
                    "pathResolver",
                    "userResolver",
                    "userAndClientResolver"
            ));

    /**
     * Redis限流器Bean - 这是RequestRateLimiter工作的关键
     * Spring会自动注入ReactiveStringRedisTemplate
     */
    @Bean
    @Primary
    public RedisRateLimiter redisRateLimiter() {
        // 使用默认配置，Spring会自动注入ReactiveStringRedisTemplate
        // 参数：replenishRate(每秒补充令牌数), burstCapacity(令牌桶容量), requestedTokens(每次消耗令牌数)
        return new RedisRateLimiter(10, 20, 1);
    }

    @Primary
    @Bean("hostResolver")
    public KeyResolver hostResolver() {
        return exchange -> Mono.just(Objects.requireNonNull(
                exchange.getRequest().getRemoteAddress()).getHostName());
    }

    @Bean("remoteIpResolver")
    public KeyResolver remoteIpResolver() {
        return exchange -> {
            String remoteIp = getRealClientIp(exchange);
            log.debug("限流IP: {}", remoteIp);
            return Mono.just(remoteIp);
        };
    }


    /**
     * 判断IP是否无效
     */
    private boolean isInvalidIp(String ip) {
        return ip == null || ip.trim().isEmpty() ||
                "unknown".equalsIgnoreCase(ip) ||
                "0:0:0:0:0:0:0:1".equals(ip) ||
                "127.0.0.1".equals(ip) ||
                "localhost".equalsIgnoreCase(ip);
    }

    @Bean("pathResolver")
    public KeyResolver pathResolver() {
        return exchange -> Mono.just(exchange.getRequest().getURI().getPath());
    }

    @Bean("globalResolver")
    public KeyResolver globalResolver() {
        return exchange -> Mono.just("globalKey");
    }

    @Bean("userResolver")
    public KeyResolver userResolver() {
        return exchange -> {
            List<String> authorizations = exchange.getRequest().getHeaders().get(HttpHeaders.AUTHORIZATION);
            if (!CollectionUtils.isEmpty(authorizations)) {
                List<String> tokens = authorizations.stream()
                        .filter(v -> v.toLowerCase().startsWith("bearer ")).toList();
                if (!CollectionUtils.isEmpty(tokens)) {
                    String accessToken = tokens.getFirst().substring(7);
                    try {
                        return Mono.just(JwtUtils.convertJwt(accessToken).getUserId());
                    } catch (Exception e) {
                        return Mono.just("NO_USERID");
                    }
                }
            }
            return Mono.just("NO_USERID");
        };
    }

    /**
     * 基于用户ID和客户端ID的组合限流键解析器
     * 从配置文件读取客户端ID列表
     */
    @Bean("userAndClientResolver")
    public KeyResolver userAndClientResolver() {
        return exchange -> {
            List<String> authorizations = exchange.getRequest().getHeaders().get(HttpHeaders.AUTHORIZATION);
            String clientId = "unknown";
            String userId = "unknown";

            // 从路由的metadata中获取需要限流的clientIds
            Route route = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);
            String clientIds = ""; // 默认为空，表示不限流
            if (route != null && route.getMetadata() != null) {
                clientIds = (String) route.getMetadata().get("rate-limit-clients");
                log.debug("从路由 [{}] 的metadata中获取到限流客户端配置: {}", route.getId(), clientIds);
            }

            // 如果没有配置限流客户端，则不进行限流
            if (clientIds == null || clientIds.isEmpty()) {
                String noLimitKey = "no_limit_" + System.currentTimeMillis();
                log.debug("路由未配置限流客户端，跳过限流，key: {}", noLimitKey);
                return Mono.just(noLimitKey);
            }

            Set<String> clientIdSet = new HashSet<>(Arrays.asList(clientIds.split(",")));

            // 从JWT Token中解析用户ID和客户端ID
            if (!CollectionUtils.isEmpty(authorizations)) {
                List<String> tokens = authorizations.stream()
                        .filter(v -> v.toLowerCase().startsWith("bearer ")).toList();
                if (!CollectionUtils.isEmpty(tokens)) {
                    String accessToken = tokens.getFirst().substring(7);
                    try {
                        JwtCreateInfo jwtCreateInfo = JwtUtils.convertJwt(accessToken);
                        clientId = jwtCreateInfo.getClientId();
                        userId = jwtCreateInfo.getUserId();

                        log.debug("从JWT解析得到 - userId: {}, clientId: {}", userId, clientId);

                    } catch (Exception e) {
                        log.warn("解析JWT Token失败: {}", e.getMessage());
                    }
                }
            }

            // 判断clientId是否在允许的集合中
            if ("*".equals(clientIds) || clientIdSet.contains(clientId)) {
                // clientId在集合中或配置为*（所有客户端），进行限流：使用 clientId_userId 组合
                String rateLimitKey = clientId + "_" + userId;
                log.debug("clientId [{}] 需要限流（配置: {}），限流key: {}", clientId, clientIds, rateLimitKey);
                return Mono.just(rateLimitKey);
            } else {
                // clientId不在集合中，不进行限流：返回一个特殊的key表示跳过限流
                String noLimitKey = clientId + "_" + userId + "_" + System.currentTimeMillis(); // 使用时间戳确保唯一性，避免限流
                log.debug("clientId [{}] 不在限流集合 {} 中，跳过限流，key: {}", clientId, clientIdSet, noLimitKey);
                return Mono.just(noLimitKey);
            }
        };
    }


    /**
     * 获取真实的客户端IP地址
     * 优先级：X-Forwarded-For > X-Real-IP > RemoteAddress
     */
    private String getRealClientIp(org.springframework.web.server.ServerWebExchange exchange) {
        // 1. 优先从 X-Forwarded-For 获取（最常用的代理头）
        List<String> xForwardedFor = exchange.getRequest().getHeaders().get("x-forwarded-for");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !isInvalidIp(xForwardedFor.get(0))) {
            // X-Forwarded-For 格式：client, proxy1, proxy2
            // 取第一个IP（真实客户端IP）
            String firstIp = xForwardedFor.get(0).split(",")[0].trim();
            if (!isInvalidIp(firstIp)) {
                return firstIp;
            }
        }

        // 2. 从 X-Real-IP 获取（Nginx常用）
        List<String> xRealIp = exchange.getRequest().getHeaders().get("x-real-ip");
        if (xRealIp != null && !xRealIp.isEmpty() && !isInvalidIp(xRealIp.get(0))) {
            return xRealIp.get(0).trim();
        }

        // 3. 从其他常见代理头获取
        String[] headers = {"x-forwarded", "forwarded-for", "forwarded"};
        for (String header : headers) {
            List<String> headerValues = exchange.getRequest().getHeaders().get(header);
            if (headerValues != null && !headerValues.isEmpty() && !isInvalidIp(headerValues.get(0))) {
                return headerValues.get(0).trim();
            }
        }

        // 4. 最后从 RemoteAddress 获取
        try {
            if (exchange.getRequest().getRemoteAddress() != null) {
                String hostString = exchange.getRequest().getRemoteAddress().getHostString();
                return hostString != null ? hostString : "unknown";
            }
        } catch (Exception e) {
            log.warn("获取RemoteAddress失败: {}", e.getMessage());
        }

        return "unknown";
    }

}
