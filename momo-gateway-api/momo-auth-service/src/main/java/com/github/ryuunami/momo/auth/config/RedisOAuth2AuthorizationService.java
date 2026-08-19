package com.github.ryuunami.momo.auth.config;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.lang.Nullable;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationCode;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 基于 Redis 的 OAuth2 授权信息存储服务
 *
 * @author ryuunami
 */
@Slf4j
@RequiredArgsConstructor
public class RedisOAuth2AuthorizationService implements OAuth2AuthorizationService {

    private static final String KEY_PREFIX = "oauth2:auth:";
    private static final String ID_KEY_PREFIX = KEY_PREFIX + "id:";
    private static final String TOKEN_KEY_PREFIX = KEY_PREFIX + "token:";

    private final StringRedisTemplate redisTemplate;
    private final RegisteredClientRepository registeredClientRepository;
    private final JsonMapper jsonMapper;

    @Override
    public void save(OAuth2Authorization authorization) {
        Assert.notNull(authorization, "authorization cannot be null");

        // 1. 计算过期时间（优先以 refresh_token 的过期时间为准）
        Duration ttl = calculateTtl(authorization);
        if (ttl.isNegative() || ttl.isZero()) {
            return;
        }

        try {
            String idKey = ID_KEY_PREFIX + authorization.getId();

            // 2. 如果开启了令牌轮换（存在旧数据且 Refresh Token 发生变更），立即删除旧的 Refresh Token 索引 Key
            String oldAuthJson = this.redisTemplate.opsForValue().get(idKey);
            if (StringUtils.hasText(oldAuthJson)) {
                try {
                    OAuth2AuthorizationDto oldDto = this.jsonMapper.readValue(oldAuthJson, OAuth2AuthorizationDto.class);
                    OAuth2Authorization.Token<OAuth2RefreshToken> currentRefreshToken = authorization.getRefreshToken();
                    String newRefreshTokenValue = currentRefreshToken != null ? currentRefreshToken.getToken().getTokenValue() : null;

                    if (oldDto.getRefreshTokenValue() != null && !oldDto.getRefreshTokenValue().equals(newRefreshTokenValue)) {
                        this.redisTemplate.delete(TOKEN_KEY_PREFIX + OAuth2ParameterNames.REFRESH_TOKEN + ":" + oldDto.getRefreshTokenValue());
                        log.debug("刷新令牌已轮换，成功作废并删除旧 Refresh Token 索引: {}", oldDto.getRefreshTokenValue());
                    }
                } catch (Exception ex) {
                    log.warn("清理旧 Refresh Token 索引时发生异常, id={}", authorization.getId(), ex);
                }
            }

            // 3. 转换为 DTO 并序列化存入 Redis 主数据
            OAuth2AuthorizationDto dto = toDto(authorization);
            String authJson = this.jsonMapper.writeValueAsString(dto);
            this.redisTemplate.opsForValue().set(idKey, authJson, ttl.toMillis(), TimeUnit.MILLISECONDS);

            // 4. 建立最新的 Refresh Token 索引 Key
            OAuth2Authorization.Token<OAuth2RefreshToken> refreshToken = authorization.getRefreshToken();
            if (refreshToken != null && refreshToken.getToken().getExpiresAt() != null) {
                Duration refreshTtl = Duration.between(Instant.now(), refreshToken.getToken().getExpiresAt());
                if (!refreshTtl.isNegative() && !refreshTtl.isZero()) {
                    this.redisTemplate.opsForValue().set(
                            TOKEN_KEY_PREFIX + OAuth2ParameterNames.REFRESH_TOKEN + ":" + refreshToken.getToken().getTokenValue(),
                            authorization.getId(),
                            refreshTtl.toMillis(), TimeUnit.MILLISECONDS);
                }
            }

            // 授权码与 State 索引（若有）
            OAuth2Authorization.Token<OAuth2AuthorizationCode> authorizationCode = authorization.getToken(OAuth2AuthorizationCode.class);
            if (authorizationCode != null) {
                this.redisTemplate.opsForValue().set(
                        TOKEN_KEY_PREFIX + OAuth2ParameterNames.CODE + ":" + authorizationCode.getToken().getTokenValue(),
                        authorization.getId(), 5, TimeUnit.MINUTES);
            }
            String state = authorization.getAttribute(OAuth2ParameterNames.STATE);
            if (StringUtils.hasText(state)) {
                this.redisTemplate.opsForValue().set(
                        TOKEN_KEY_PREFIX + OAuth2ParameterNames.STATE + ":" + state,
                        authorization.getId(), 5, TimeUnit.MINUTES);
            }
        } catch (Exception e) {
            log.error("保存 OAuth2Authorization 到 Redis 失败, id={}", authorization.getId(), e);
            throw new RuntimeException("Redis 序列化保存异常", e);
        }
    }

    @Override
    public void remove(OAuth2Authorization authorization) {
        Assert.notNull(authorization, "authorization cannot be null");
        List<String> keysToDelete = new ArrayList<>();
        keysToDelete.add(ID_KEY_PREFIX + authorization.getId());

        if (authorization.getRefreshToken() != null) {
            keysToDelete.add(TOKEN_KEY_PREFIX + OAuth2ParameterNames.REFRESH_TOKEN + ":" + authorization.getRefreshToken().getToken().getTokenValue());
        }
        OAuth2Authorization.Token<OAuth2AuthorizationCode> authorizationCode = authorization.getToken(OAuth2AuthorizationCode.class);
        if (authorizationCode != null) {
            keysToDelete.add(TOKEN_KEY_PREFIX + OAuth2ParameterNames.CODE + ":" + authorizationCode.getToken().getTokenValue());
        }
        String state = authorization.getAttribute(OAuth2ParameterNames.STATE);
        if (StringUtils.hasText(state)) {
            keysToDelete.add(TOKEN_KEY_PREFIX + OAuth2ParameterNames.STATE + ":" + state);
        }

        this.redisTemplate.delete(keysToDelete);
    }

    @Nullable
    @Override
    public OAuth2Authorization findById(String id) {
        Assert.hasText(id, "id cannot be empty");
        String authJson = this.redisTemplate.opsForValue().get(ID_KEY_PREFIX + id);
        if (!StringUtils.hasText(authJson)) {
            return null;
        }
        try {
            OAuth2AuthorizationDto dto = this.jsonMapper.readValue(authJson, OAuth2AuthorizationDto.class);
            return toObject(dto);
        } catch (Exception e) {
            log.error("从 Redis 反序列化 OAuth2Authorization 失败, id={}", id, e);
            return null;
        }
    }

    @Nullable
    @Override
    public OAuth2Authorization findByToken(String token, @Nullable OAuth2TokenType tokenType) {
        Assert.hasText(token, "token cannot be empty");

        String id = null;
        if (tokenType != null) {
            id = this.redisTemplate.opsForValue().get(TOKEN_KEY_PREFIX + tokenType.getValue() + ":" + token);
        } else {
            // 未指定类型时，优先按 Refresh Token 匹配，其次按授权码/State 匹配
            id = this.redisTemplate.opsForValue().get(TOKEN_KEY_PREFIX + OAuth2ParameterNames.REFRESH_TOKEN + ":" + token);
            if (id == null) {
                id = this.redisTemplate.opsForValue().get(TOKEN_KEY_PREFIX + OAuth2ParameterNames.CODE + ":" + token);
            }
            if (id == null) {
                id = this.redisTemplate.opsForValue().get(TOKEN_KEY_PREFIX + OAuth2ParameterNames.STATE + ":" + token);
            }
        }

        if (id == null) {
            return null;
        }
        return findById(id);
    }

    private Duration calculateTtl(OAuth2Authorization authorization) {
        Instant now = Instant.now();
        // 1. 优先使用 refresh_token 的过期时间作为整个会话在 Redis 中的存活 TTL
        if (authorization.getRefreshToken() != null && authorization.getRefreshToken().getToken().getExpiresAt() != null) {
            return Duration.between(now, authorization.getRefreshToken().getToken().getExpiresAt());
        }
        // 2. 其次使用 access_token 的过期时间
        if (authorization.getAccessToken() != null && authorization.getAccessToken().getToken().getExpiresAt() != null) {
            return Duration.between(now, authorization.getAccessToken().getToken().getExpiresAt());
        }
        // 3. 兜底 5 分钟
        return Duration.ofMinutes(5);
    }

    private OAuth2AuthorizationDto toDto(OAuth2Authorization authorization) {
        OAuth2AuthorizationDto dto = new OAuth2AuthorizationDto();
        dto.setId(authorization.getId());
        dto.setRegisteredClientId(authorization.getRegisteredClientId());
        dto.setPrincipalName(authorization.getPrincipalName());
        dto.setAuthorizationGrantType(authorization.getAuthorizationGrantType().getValue());
        dto.setAuthorizedScopes(authorization.getAuthorizedScopes());
        dto.setAttributes(writeMap(authorization.getAttributes()));
        dto.setState(authorization.getAttribute(OAuth2ParameterNames.STATE));

        // Authorization Code
        OAuth2Authorization.Token<OAuth2AuthorizationCode> authorizationCode =
                authorization.getToken(OAuth2AuthorizationCode.class);
        if (authorizationCode != null) {
            dto.setAuthorizationCodeValue(authorizationCode.getToken().getTokenValue());
            dto.setAuthorizationCodeIssuedAt(authorizationCode.getToken().getIssuedAt());
            dto.setAuthorizationCodeExpiresAt(authorizationCode.getToken().getExpiresAt());
            dto.setAuthorizationCodeMetadata(writeMap(authorizationCode.getMetadata()));
        }

        // Access Token
        OAuth2Authorization.Token<OAuth2AccessToken> accessToken =
                authorization.getToken(OAuth2AccessToken.class);
        if (accessToken != null) {
            dto.setAccessTokenValue(accessToken.getToken().getTokenValue());
            dto.setAccessTokenIssuedAt(accessToken.getToken().getIssuedAt());
            dto.setAccessTokenExpiresAt(accessToken.getToken().getExpiresAt());
            dto.setAccessTokenType(accessToken.getToken().getTokenType().getValue());
            dto.setAccessTokenScopes(accessToken.getToken().getScopes());
            dto.setAccessTokenMetadata(writeMap(accessToken.getMetadata()));
        }

        // Refresh Token
        OAuth2Authorization.Token<OAuth2RefreshToken> refreshToken =
                authorization.getToken(OAuth2RefreshToken.class);
        if (refreshToken != null) {
            dto.setRefreshTokenValue(refreshToken.getToken().getTokenValue());
            dto.setRefreshTokenIssuedAt(refreshToken.getToken().getIssuedAt());
            dto.setRefreshTokenExpiresAt(refreshToken.getToken().getExpiresAt());
            dto.setRefreshTokenMetadata(writeMap(refreshToken.getMetadata()));
        }

        // Oidc ID Token
        OAuth2Authorization.Token<OidcIdToken> oidcIdToken =
                authorization.getToken(OidcIdToken.class);
        if (oidcIdToken != null) {
            dto.setOidcIdTokenValue(oidcIdToken.getToken().getTokenValue());
            dto.setOidcIdTokenIssuedAt(oidcIdToken.getToken().getIssuedAt());
            dto.setOidcIdTokenExpiresAt(oidcIdToken.getToken().getExpiresAt());
            dto.setOidcIdTokenMetadata(writeMap(oidcIdToken.getMetadata()));
            dto.setOidcIdTokenClaims(oidcIdToken.getClaims());
        }

        return dto;
    }

    private OAuth2Authorization toObject(OAuth2AuthorizationDto dto) {
        RegisteredClient registeredClient = this.registeredClientRepository.findById(dto.getRegisteredClientId());
        if (registeredClient == null) {
            throw new DataRetrievalFailureException(
                    "未找到 ID 为 '" + dto.getRegisteredClientId() + "' 的 RegisteredClient 客户端配置");
        }

        OAuth2Authorization.Builder builder = OAuth2Authorization.withRegisteredClient(registeredClient)
                .id(dto.getId())
                .principalName(dto.getPrincipalName())
                .authorizationGrantType(new AuthorizationGrantType(dto.getAuthorizationGrantType()))
                .authorizedScopes(dto.getAuthorizedScopes())
                .attributes(attributes -> attributes.putAll(parseMap(dto.getAttributes())));

        if (dto.getState() != null) {
            builder.attribute(OAuth2ParameterNames.STATE, dto.getState());
        }

        // Authorization Code
        if (dto.getAuthorizationCodeValue() != null) {
            OAuth2AuthorizationCode authorizationCode = new OAuth2AuthorizationCode(
                    dto.getAuthorizationCodeValue(),
                    dto.getAuthorizationCodeIssuedAt(),
                    dto.getAuthorizationCodeExpiresAt());
            builder.token(authorizationCode, metadata -> metadata.putAll(parseMap(dto.getAuthorizationCodeMetadata())));
        }

        // Access Token
        if (dto.getAccessTokenValue() != null) {
            OAuth2AccessToken.TokenType tokenType = null;
            if (OAuth2AccessToken.TokenType.BEARER.getValue().equalsIgnoreCase(dto.getAccessTokenType())) {
                tokenType = OAuth2AccessToken.TokenType.BEARER;
            }
            Objects.requireNonNull(tokenType, "tokenType must not be null");
            OAuth2AccessToken accessToken = new OAuth2AccessToken(
                    tokenType,
                    dto.getAccessTokenValue(),
                    dto.getAccessTokenIssuedAt(),
                    dto.getAccessTokenExpiresAt(),
                    dto.getAccessTokenScopes());
            builder.token(accessToken, metadata -> metadata.putAll(parseMap(dto.getAccessTokenMetadata())));
        }

        // Refresh Token
        if (dto.getRefreshTokenValue() != null) {
            OAuth2RefreshToken refreshToken = new OAuth2RefreshToken(
                    dto.getRefreshTokenValue(),
                    dto.getRefreshTokenIssuedAt(),
                    dto.getRefreshTokenExpiresAt());
            builder.token(refreshToken, metadata -> metadata.putAll(parseMap(dto.getRefreshTokenMetadata())));
        }

        // OIDC ID Token
        if (dto.getOidcIdTokenValue() != null) {
            OidcIdToken oidcIdToken = new OidcIdToken(
                    dto.getOidcIdTokenValue(),
                    dto.getOidcIdTokenIssuedAt(),
                    dto.getOidcIdTokenExpiresAt(),
                    dto.getOidcIdTokenClaims());
            builder.token(oidcIdToken, metadata -> metadata.putAll(parseMap(dto.getOidcIdTokenMetadata())));
        }

        return builder.build();
    }

    private String writeMap(Map<String, Object> map) {
        if (CollectionUtils.isEmpty(map)) {
            return "{}";
        }
        try {
            return this.jsonMapper.writeValueAsString(map);
        } catch (Exception ex) {
            throw new IllegalArgumentException(ex.getMessage(), ex);
        }
    }

    private Map<String, Object> parseMap(String data) {
        if (!StringUtils.hasText(data)) {
            return Collections.emptyMap();
        }
        try {
            return this.jsonMapper.readValue(data, new TypeReference<Map<String, Object>>() {});
        } catch (Exception ex) {
            throw new IllegalArgumentException(ex.getMessage(), ex);
        }
    }

    /**
     * Redis 存储使用的传输实体类
     */
    @Data
    public static class OAuth2AuthorizationDto {
        private String id;
        private String registeredClientId;
        private String principalName;
        private String authorizationGrantType;
        private Set<String> authorizedScopes;
        private String attributes;
        private String state;

        private String authorizationCodeValue;
        private Instant authorizationCodeIssuedAt;
        private Instant authorizationCodeExpiresAt;
        private String authorizationCodeMetadata;

        private String accessTokenValue;
        private Instant accessTokenIssuedAt;
        private Instant accessTokenExpiresAt;
        private String accessTokenType;
        private Set<String> accessTokenScopes;
        private String accessTokenMetadata;

        private String refreshTokenValue;
        private Instant refreshTokenIssuedAt;
        private Instant refreshTokenExpiresAt;
        private String refreshTokenMetadata;

        private String oidcIdTokenValue;
        private Instant oidcIdTokenIssuedAt;
        private Instant oidcIdTokenExpiresAt;
        private String oidcIdTokenMetadata;
        private Map<String, Object> oidcIdTokenClaims;
    }
}
