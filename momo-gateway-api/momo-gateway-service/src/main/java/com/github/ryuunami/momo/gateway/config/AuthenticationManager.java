package com.github.ryuunami.momo.gateway.config;

import com.github.ryuunami.momo.gateway.utils.RedisKeyUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 令牌校验
 * 1. 校验JWT令牌
 * 2. 校验JWT是否单用户
 * 3. 校验JWT是否被作废
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/10/23 14:09
 */
@Slf4j
public class AuthenticationManager implements ReactiveAuthenticationManager {

    private final  ReactiveJwtDecoder reactiveJwtDecoder;
    private final ReactiveStringRedisTemplate redisTemplate;
    private final Set<String> clientIds;
    private final boolean allowedTokenInvalid;
    private final int tokenExpireHours;

    public AuthenticationManager(
            ReactiveJwtDecoder reactiveJwtDecoder,
            ReactiveStringRedisTemplate reactiveStringRedisTemplate,
            String singleTokenClient,
            boolean allowedTokenInvalid,
            int tokenExpireHours
    ) {
        this.reactiveJwtDecoder = reactiveJwtDecoder;
        this.redisTemplate = reactiveStringRedisTemplate;
        if (StringUtils.isNotBlank(singleTokenClient) && !"none".equals(singleTokenClient)) {
            this.clientIds = Set.of(singleTokenClient.split(","));
        } else {
            this.clientIds = Set.of();
        }
        this.allowedTokenInvalid = allowedTokenInvalid;
        this.tokenExpireHours = tokenExpireHours;
    }

    @Override
    public Mono<Authentication> authenticate(Authentication authentication) {
        if(clientIds.isEmpty() && !allowedTokenInvalid){
            // 如果没有开启单点登录和Token作废检查，直接解码JWT并创建认证对象
            return Mono.justOrEmpty(authentication)
                    .filter(a -> a instanceof BearerTokenAuthenticationToken)
                    .cast(BearerTokenAuthenticationToken.class)
                    .flatMap(token -> reactiveJwtDecoder.decode(token.getToken())
                            .map(this::createAuthenticationToken));
        }
        return Mono.justOrEmpty(authentication)
                .filter(a -> a instanceof BearerTokenAuthenticationToken)
                .cast(BearerTokenAuthenticationToken.class)
                .map(BearerTokenAuthenticationToken::getToken)
                .flatMap(accessToken -> reactiveJwtDecoder.decode(accessToken)
                        .flatMap(jwt -> {
                            String clientId = jwt.getClaimAsString("client_id");
                            String userId = jwt.getClaimAsString("id");
                            String realName = jwt.getClaimAsString("realName");
                            if(StringUtils.isNotBlank(realName) && realName.endsWith("(Simulation)")){
                                // 模拟用户，也需要创建包含权限的认证对象
                                return Mono.just(createAuthenticationToken(jwt));
                            }
                            Instant expiresAtInstant = jwt.getExpiresAt();
                            // 空的exp字段
                            if (expiresAtInstant == null) {
                                return Mono.error(getJwtErrors("JWT令牌验证失败: 不允许空的exp令牌","不允许空的exp令牌"));
                            }
                            // 不存在clientId或userId，跳过验证但仍需创建认证对象
                            if (StringUtils.isBlank(clientId) || StringUtils.isBlank(userId)) {
                                return Mono.just(createAuthenticationToken(jwt));
                            }
                            long currentTokenTime = expiresAtInstant.getEpochSecond();
                            
                            // 构建校验链：先执行单用户登录校验，再执行令牌作废校验
                            // 初始化为包含权限信息的认证对象
                            Mono<Authentication> validationChain = Mono.just(createAuthenticationToken(jwt));
                            
                            // 单用户登录校验
                            if (clientIds.contains(clientId)) {
                                String redisKey = RedisKeyUtils.JWT_SINGLE_LIMTT.val() + clientId + ":" + userId;
                                validationChain = redisTemplate.opsForValue().get(redisKey)
                                        .flatMap(storedTimeStr -> {
                                            try {
                                                long storedExpireTime = Long.parseLong(storedTimeStr);
                                                
                                                if (currentTokenTime < storedExpireTime) {
                                                    // JWT过期时间小于Redis中记录的时间，返回错误
                                                    return Mono.error(getJwtErrors("JWT令牌已作废","JWT令牌已作废，请使用最新的令牌"));
                                                } else if (currentTokenTime > storedExpireTime) {
                                                    // JWT过期时间大于Redis中记录的时间，更新Redis
                                                    Authentication authToken = createAuthenticationToken(jwt);
                                                    return redisTemplate.opsForValue()
                                                            .set(redisKey, String.valueOf(currentTokenTime), Duration.ofHours(tokenExpireHours))
                                                            .then(Mono.just(authToken));
                                                } else {
                                                    // JWT过期时间等于Redis中记录的时间，不处理
                                                    return Mono.just(createAuthenticationToken(jwt));
                                                }
                                            } catch (NumberFormatException e) {
                                                log.warn("Redis中存储的过期时间格式错误，重新设置: {}", e.getMessage());
                                                // 格式错误，重新设置
                                                Authentication authToken = createAuthenticationToken(jwt);
                                                return redisTemplate.opsForValue()
                                                        .set(redisKey, String.valueOf(currentTokenTime), Duration.ofHours(tokenExpireHours))
                                                        .then(Mono.just(authToken));
                                            }
                                        })
                                        .switchIfEmpty(Mono.defer(() -> {
                                            // Redis中没有这个key，记录JWT过期时间
                                            log.info("首次记录用户{}的JWT过期时间: {}", userId, currentTokenTime);
                                            Authentication authToken = createAuthenticationToken(jwt);
                                            return redisTemplate.opsForValue()
                                                    .set(redisKey, String.valueOf(currentTokenTime), Duration.ofHours(tokenExpireHours))
                                                    .then(Mono.just(authToken));
                                        }));
                            }
                            
                            // 令牌作废校验 - 在单用户登录校验之后执行
                            if (allowedTokenInvalid) {
                                String redisUserLimitKey = RedisKeyUtils.JWT_LIMIT_USER.val() + clientId + ":" + userId;
                                String redisAllLimitKey = RedisKeyUtils.JWT_LIMIT_ALL.val() + clientId;
                                
                                validationChain = validationChain.flatMap(auth -> {
                                    // 并行读取用户级别和客户端级别的作废时间
                                    Mono<Long> userLimitTime = redisTemplate.opsForValue().get(redisUserLimitKey)
                                            .map(timeStr -> {
                                                try {
                                                    return Long.parseLong(timeStr);
                                                } catch (NumberFormatException e) {
                                                    log.warn("用户级别作废时间格式错误: {}", e.getMessage());
                                                    return 0L;
                                                }
                                            })
                                            .defaultIfEmpty(0L);
                                    
                                    Mono<Long> allLimitTime = redisTemplate.opsForValue().get(redisAllLimitKey)
                                            .map(timeStr -> {
                                                try {
                                                    return Long.parseLong(timeStr);
                                                } catch (NumberFormatException e) {
                                                    log.warn("客户端级别作废时间格式错误: {}", e.getMessage());
                                                    return 0L;
                                                }
                                            })
                                            .defaultIfEmpty(0L);
                                    
                                    // 合并两个时间，取最大值进行比较
                                    return Mono.zip(userLimitTime, allLimitTime)
                                            .flatMap(tuple -> {
                                                long userLimit = tuple.getT1();
                                                long allLimit = tuple.getT2();
                                                
                                                // 取两者中的最大值
                                                long maxLimitTime = Math.max(userLimit, allLimit);
                                                
                                                // 如果没有设置任何作废时间，直接返回认证对象
                                                if (maxLimitTime <= 0) {
                                                    log.debug("未设置令牌作废时间，跳过作废检查");
                                                    return Mono.just(auth);
                                                }
                                                
                                                // 比较作废时间与令牌过期时间
                                                if (maxLimitTime > currentTokenTime) {
                                                    // Redis中记录的作废时间大于令牌过期时间，令牌已被作废
                                                    String errorMsg = String.format("令牌已被作废 - 作废时间: %d, 令牌过期时间: %d", 
                                                            maxLimitTime, currentTokenTime);
                                                    log.warn("用户 {} 的令牌已被作废: {}", userId, errorMsg);
                                                    
                                                    return Mono.error(getJwtErrors("JWT令牌已作废", 
                                                            "令牌已被系统作废，请重新获取令牌"));
                                                } else {
                                                    // 令牌未被作废
                                                    log.debug("令牌作废检查通过 - 作废时间: {}, 令牌过期时间: {}", 
                                                            maxLimitTime, currentTokenTime);
                                                    return Mono.just(auth);
                                                }
                                            });
                                });
                            }
                            
                            return validationChain;
                        })
                        .onErrorMap(ex -> getJwtErrors( ex.getMessage(), ex.getMessage()))
                ).cast(Authentication.class);
    }

    /**
     * 从JWT创建包含权限信息的认证对象
     * 
     * @param jwt JWT对象
     * @return JwtAuthenticationToken 包含权限信息的认证对象
     */
    private Authentication createAuthenticationToken(Jwt jwt) {
        // 从JWT中提取权限信息
        // 假设JWT中的权限字段名为 "auths"，格式为逗号分隔的字符串
        Collection<GrantedAuthority> authorities = extractAuthorities(jwt);
        
        // 创建 JwtAuthenticationToken，包含JWT、principal和权限信息
        JwtAuthenticationToken authenticationToken = new JwtAuthenticationToken(jwt, authorities);
        
        log.debug("创建认证对象 - 用户: {}, 权限: {}", 
                jwt.getClaimAsString("id"), 
                authorities.stream().map(GrantedAuthority::getAuthority).collect(Collectors.joining(",")));
        
        return authenticationToken;
    }
    
    /**
     * 从JWT中提取权限信息
     * 
     * @param jwt JWT对象
     * @return 权限集合
     */
    private Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        // 尝试从多个可能的claim字段中提取权限
        // 1. 优先从 "auths" 字段提取（逗号分隔的字符串）
        String authsStr = jwt.getClaimAsString("auth");
        if (StringUtils.isNotBlank(authsStr)) {
            return Arrays.stream(authsStr.split(","))
                    .map(String::trim)
                    .filter(StringUtils::isNotBlank)
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());
        }
        
        // 2. 尝试从 "authorities" 字段提取（标准OAuth2字段）
        Object authoritiesClaim = jwt.getClaim("authorities");
        if (authoritiesClaim instanceof Collection) {
            return ((Collection<?>) authoritiesClaim).stream()
                    .filter(Objects::nonNull)
                    .map(Object::toString)
                    .map(String::trim)
                    .filter(StringUtils::isNotBlank)
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());
        }
        
        // 如果没有找到任何权限信息，返回空集合
        log.warn(" JWT中未找到权限信息 - 用户: {}", jwt.getClaimAsString("id"));
        return Collections.emptyList();
    }

    private JwtValidationException getJwtErrors(String message, String description) {
        return new JwtValidationException(message,
                List.of(new OAuth2Error(
                        "invalid_token",
                        description,
                        null
                )));
    }
}
