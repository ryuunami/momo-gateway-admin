package com.github.ryuunami.momo.gateway.config;

import com.github.ryuunami.momo.gateway.utils.RedisKeyUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.authorization.ReactiveAuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.authorization.AuthorizationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
public class AccessManager implements ReactiveAuthorizationManager<AuthorizationContext> {
    private final Set<String> permitAll = new HashSet<>();

    private static final AntPathMatcher antPathMatcher = new AntPathMatcher();

    private final ReactiveStringRedisTemplate reactiveStringRedisTemplate;

    private final ReactiveJwtDecoder reactiveJwtDecoder;

    @Value("${gateway.check-auth:true}")
    private boolean checkAuth;
    @Value("${gateway.no-verify-header:none}")
    private String noVerifyHeader;

    public AccessManager(ReactiveStringRedisTemplate reactiveStringRedisTemplate,
                         ReactiveJwtDecoder reactiveJwtDecoder
    ) {
        this.reactiveStringRedisTemplate = reactiveStringRedisTemplate;
        this.reactiveJwtDecoder = reactiveJwtDecoder;
        // 不进行验证的URL
        permitAll.add("/");
        permitAll.add("/exchange/webjars/**");
        permitAll.add("/exchange/swagger-ui.html");
        permitAll.add("/v3/api-docs/**");
        permitAll.add("/auth/**");
        permitAll.add("/actuator/**");
        permitAll.add("/exchange/state/health");
        permitAll.add("/exchange/cache/init/filter");
    }

    @Override
    public Mono<AuthorizationResult> authorize(Mono<Authentication> mono, AuthorizationContext authorizationContext) {
        ServerWebExchange exchange = authorizationContext.getExchange();
        String requestPath = exchange.getRequest().getURI().getPath();
        String method = exchange.getRequest().getMethod().toString();
        if (!checkAuth) {
            return Mono.just(new AuthorizationDecision(true));
        }
        if (permitAll(requestPath)) {
            return Mono.just(new AuthorizationDecision(true));
        }
        HttpHeaders headers = exchange.getRequest().getHeaders();
        List<String> list = headers.get(HttpHeaders.AUTHORIZATION);
        // Basic认证，放行
        if (list != null && !list.isEmpty() && list.stream().anyMatch(x -> x.contains("Basic"))) {
            return Mono.just(new AuthorizationDecision(true));
        }
        // 无认证信息，放行
        if (list == null && "none".equals(noVerifyHeader)) {// 不校验
            return Mono.just(new AuthorizationDecision(true));
        } else {
            // 有执行Header，放行
            List<String> header = headers.get(noVerifyHeader);
            if (header != null && !header.isEmpty()) {
                return Mono.just(new AuthorizationDecision(true));
            }
        }
        return checkAuthorities(mono, requestPath, method.toUpperCase());
    }

    /**
     * 校验是否属于静态资源
     *
     * @param requestPath 请求路径
     * @return
     */
    private boolean permitAll(String requestPath) {
        return permitAll.stream().anyMatch(r -> antPathMatcher.match(r, requestPath));
    }

    /**
     * 权限校验
     *
     * @param authMo      Authentication
     * @param requestPath 请求路径
     * @param method      HTTP方法
     * @return
     */
    private Mono<AuthorizationResult> checkAuthorities(Mono<Authentication> authMo, String requestPath, String method) {
        return authMo.flatMap(auth -> {
//                    if (auth instanceof BearerTokenAuthenticationToken bearer) {
//                        bearer.getToken()
//                    }
            // 直接使用已经认证成功的 Authentication 对象
            // 如果到这一步，说明JWT已经通过认证，现在只需要检查权限（授权）
            return isCheckAuth(auth, requestPath, method)
                    .map(AuthorizationDecision::new);
        });
    }

    /**
     * Redis权限校验（响应式）- 使用Hash结构优化性能
     *
     * @param auth        已认证的用户信息
     * @param requestPath 请求路径
     * @param method      HTTP方法
     * @return Mono<Boolean> true-有权限，false-无权限
     */
    private Mono<Boolean> isCheckAuth(Authentication auth, String requestPath, String method) {
        // 取得路径第一个前缀，一般是项目总路径
        String[] split = requestPath.split("/");
        String appBasicPath = "";
        if (split.length >= 2) {
            appBasicPath = "/" + split[1];
        } else {
            // 路径格式不正确，默认放行
            return Mono.just(true);
        }

        // 构建Hash结构的Redis Key: JWT_AUTH:{METHOD}:{APP_PATH}
        // 例如: JWT_AUTH:GET:/exchange-gateway
        String redisKey = RedisKeyUtils.JWT_AUTH.val() + method.toUpperCase() + ":" + appBasicPath;

        log.debug("开始权限校验 - Redis Key: {}, 请求路径: {}", redisKey, requestPath);

        // 一次性获取该项目下所有路径的权限配置（Hash结构）
        return reactiveStringRedisTemplate.opsForHash()
                .entries(redisKey)
                .collectMap(
                        entry -> entry.getKey().toString(),    // pathPattern (Hash的field)
                        entry -> entry.getValue().toString()   // permissions (Hash的value)
                )
                .flatMap(pathPermissionMap -> {
                    // 如果Hash为空，说明该项目未配置权限，默认放行
                    if (pathPermissionMap.isEmpty()) {
                        log.debug("未找到权限配置 - Redis Key: {}, 默认放行", redisKey);
                        return Mono.just(true);
                    }

                    // 在内存中进行路径匹配（AntPathMatcher）
                    // 优先精确匹配，再通配符匹配
                    String matchedPattern = null;
                    String requiredPermissions = null;

                    // 1. 先尝试精确匹配（性能最优）
                    if (pathPermissionMap.containsKey(requestPath)) {
                        matchedPattern = requestPath;
                        requiredPermissions = pathPermissionMap.get(requestPath);
                    } else {
                        // 2. 再尝试通配符匹配
                        for (String pathPattern : pathPermissionMap.keySet()) {
                            if (antPathMatcher.match(pathPattern, requestPath)) {
                                matchedPattern = pathPattern;
                                requiredPermissions = pathPermissionMap.get(pathPattern);
                                break; // 找到第一个匹配的即停止
                            }
                        }
                    }

                    // 未找到匹配的路径配置，默认放行
                    if (matchedPattern == null) {
                        log.debug("路径未匹配任何权限规则 - 请求路径: {}, 默认放行", requestPath);
                        return Mono.just(true);
                    }

                    log.debug("路径匹配成功 - 模式: {}, 请求路径: {}, 所需权限: {}",
                            matchedPattern, requestPath, requiredPermissions);

                    // 如果权限字符串为空，表示该路径无需权限验证，直接放行
                    if (!StringUtils.hasText(requiredPermissions)) {
                        log.debug("该路径无需权限验证，直接放行");
                        return Mono.just(true);
                    }

                    // 从 Authentication 对象中获取用户权限集合
                    // 避免重复解析JWT，提高性能，并确保授权失败返回403而不是401
                    Set<String> userAuths = auth.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority)
                            .collect(Collectors.toSet());

                    log.debug("权限验证 - 用户权限: {}, 所需权限: {}", userAuths, requiredPermissions);

                    // 如果用户没有任何权限，禁止访问
                    if (userAuths.isEmpty()) {
                        log.warn("用户无任何权限，拒绝访问 - 路径: {}", requestPath);
                        return Mono.just(false);
                    }

                    // 将所需权限字符串按逗号分割成集合
                    Set<String> requiredAuths = Arrays.stream(requiredPermissions.split(","))
                            .map(String::trim)
                            .filter(StringUtils::hasText)
                            .collect(Collectors.toSet());

                    // 判断用户权限集合与所需权限集合是否有交集
                    boolean hasPermission = userAuths.stream().anyMatch(requiredAuths::contains);

                    if (hasPermission) {
                        log.debug("权限验证通过 - 路径: {}", requestPath);
                    } else {
                        log.warn("权限验证失败 - 路径: {}, 用户权限: {}, 所需权限: {}",
                                requestPath, userAuths, requiredAuths);
                    }
                    return Mono.just(hasPermission);

                })
                .defaultIfEmpty(true) // Hash不存在时默认放行
                .doOnError(error -> log.error("权限验证过程中发生错误 - 路径: {}, 错误: {}",
                        requestPath, error.getMessage(), error))
                .onErrorReturn(true); // 发生错误时，为了不影响业务，默认放行
    }
}
