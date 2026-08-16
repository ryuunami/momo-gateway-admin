package com.github.ryuunami.momo.auth.config.provide.password;

import io.micrometer.common.lang.Nullable;
import lombok.Getter;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationGrantAuthenticationToken;
import org.springframework.util.Assert;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 用户名密码模式token
 *
 * @author ryuunami
 */
public class CustomUsernamePasswordAuthenticationToken extends OAuth2AuthorizationGrantAuthenticationToken {
    /**
     * -- GETTER --
     * Returns the username.
     */
    @Getter
    private final String username;
    private final String password;
    /**
     * -- GETTER --
     * Returns the requested scope(s).
     */
    @Getter
    private final Set<String> scopes;

    /**
     * Constructs an {@code UsernamePasswordAuthenticationToken} using the provided parameters.
     *
     * @param username             the username
     * @param password             the password
     * @param clientPrincipal      the authenticated client principal
     * @param scopes               the requested scope(s)
     * @param additionalParameters the additional parameters
     */
    public CustomUsernamePasswordAuthenticationToken(String username,
                                                     String password,
                                                     Authentication clientPrincipal,
                                                     @Nullable Set<String> scopes,
                                                     @Nullable Map<String, Object> additionalParameters) {
        super(new AuthorizationGrantType("password"), clientPrincipal, additionalParameters);
        Assert.hasText(username, "username cannot be empty");
        Assert.hasText(password, "password cannot be empty");
        this.username = username;
        this.password = password;
        this.scopes = Collections.unmodifiableSet(
                scopes != null ? new HashSet<>(scopes) : Collections.emptySet());
    }

    /**
     * Returns the password.
     *
     * @return the password
     */
    @Nullable
    public String getPassword() {
        return this.password;
    }

}
