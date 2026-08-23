package com.github.ryuunami.momo.auth.config.provide;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.oidc.authentication.OidcUserInfoAuthenticationContext;
import org.springframework.security.oauth2.server.authorization.oidc.authentication.OidcUserInfoAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.util.Assert;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

/**
 * 无状态 OIDC UserInfo 认证提供者
 * 适配 JWT 离线公钥验签场景，直接基于 SecurityContext 中的 JwtAuthenticationToken 解析用户信息，
 * 无需依赖 Redis/数据库中存储的 OAuth2Authorization 记录。
 *
 * @author ryuunami
 */
public class StatelessOidcUserInfoAuthenticationProvider implements AuthenticationProvider {

    private static final AuthorizationGrantType GRANT_TYPE_PASSWORD = new AuthorizationGrantType("password");

    private final Function<OidcUserInfoAuthenticationContext, OidcUserInfo> userInfoMapper;

    public StatelessOidcUserInfoAuthenticationProvider(Function<OidcUserInfoAuthenticationContext, OidcUserInfo> userInfoMapper) {
        Assert.notNull(userInfoMapper, "userInfoMapper cannot be null");
        this.userInfoMapper = userInfoMapper;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        OidcUserInfoAuthenticationToken userInfoAuthentication =
                (OidcUserInfoAuthenticationToken) authentication;

        if (!(userInfoAuthentication.getPrincipal() instanceof JwtAuthenticationToken principal)) {
            throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_TOKEN);
        }

        if (!principal.isAuthenticated()) {
            throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_TOKEN);
        }

        Jwt jwt = principal.getToken();
        List<String> scopesList = jwt.getClaimAsStringList("scope");
        Set<String> scopes = (scopesList != null) ? new HashSet<>(scopesList) : Collections.emptySet();

        // 1. 从 JWT 元数据构造 OAuth2AccessToken
        OAuth2AccessToken accessToken = new OAuth2AccessToken(
                OAuth2AccessToken.TokenType.BEARER,
                jwt.getTokenValue(),
                jwt.getIssuedAt(),
                jwt.getExpiresAt(),
                scopes
        );

        // 2. 构造轻量级纯内存 RegisteredClient 与 OAuth2Authorization 对象，满足 Context 的断言约束
        List<String> audList = jwt.getAudience();
        String clientId = (audList != null && !audList.isEmpty()) ? audList.getFirst() : "sys";
        String principalName = jwt.getSubject() != null ? jwt.getSubject() : principal.getName();

        RegisteredClient registeredClient = RegisteredClient.withId(clientId)
                .clientId(clientId)
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(GRANT_TYPE_PASSWORD)
                .build();

        OAuth2Authorization authorization = OAuth2Authorization.withRegisteredClient(registeredClient)
                .id(jwt.getId() != null ? jwt.getId() : UUID.randomUUID().toString())
                .principalName(principalName)
                .authorizationGrantType(GRANT_TYPE_PASSWORD)
                .authorizedScopes(scopes)
                .token(accessToken, (metadata) -> metadata.put(OAuth2Authorization.Token.CLAIMS_METADATA_NAME, jwt.getClaims()))
                .build();

        // 3. 构造 OidcUserInfoAuthenticationContext 上下文对象（传入 userInfoAuthentication，并通过链式注入 authorization 与 accessToken）
        OidcUserInfoAuthenticationContext context = OidcUserInfoAuthenticationContext.with(userInfoAuthentication)
                .authorization(authorization)
                .accessToken(accessToken)
                .build();

        OidcUserInfo userInfo = this.userInfoMapper.apply(context);

        return new OidcUserInfoAuthenticationToken(principal, userInfo);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return OidcUserInfoAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
