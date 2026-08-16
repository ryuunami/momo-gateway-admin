package com.github.ryuunami.momo.auth.config.provide.password;

import com.github.ryuunami.momo.auth.config.provide.TokenBuilder;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2Token;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.util.Assert;


/**
 * An {@link AuthenticationProvider} implementation for the OAuth 2.0 Resource Owner Password Credentials Grant.
 *
 * @since 0.0.1
 * @see CustomUsernamePasswordAuthenticationToken
 * @see OAuth2AuthorizationService
 * @see OAuth2TokenGenerator
 * @see <a target="_blank" href="https://datatracker.ietf.org/doc/html/rfc6749#section-4.3">Section 4.3 Resource Owner Password Credentials Grant</a>
 */
public class CustomUsernamePasswordAuthenticationProvider implements AuthenticationProvider {
    private static final String ERROR_URI = "https://datatracker.ietf.org/doc/html/rfc6749#section-4.3";
    private static final OAuth2TokenType ID_TOKEN_TOKEN_TYPE = new OAuth2TokenType(OidcParameterNames.ID_TOKEN);
    private final Log logger = LogFactory.getLog(getClass());
    private final OAuth2AuthorizationService authorizationService;
    private final OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructs an {@code OAuth2ResourceOwnerPasswordCredentialsAuthenticationProvider} using the provided parameters.
     *
     * @param authorizationService the authorization service
     * @param tokenGenerator the token generator
     * @param userDetailsService the user details service
     * @param passwordEncoder the password encoder
     * @since 0.2.3
     */
    public CustomUsernamePasswordAuthenticationProvider(OAuth2AuthorizationService authorizationService,
                                                                        OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator,
                                                                        UserDetailsService userDetailsService,
                                                                        PasswordEncoder passwordEncoder) {
        Assert.notNull(authorizationService, "authorizationService cannot be null");
        Assert.notNull(tokenGenerator, "tokenGenerator cannot be null");
        Assert.notNull(userDetailsService, "userDetailsService cannot be null");
        Assert.notNull(passwordEncoder, "passwordEncoder cannot be null");
        this.authorizationService = authorizationService;
        this.tokenGenerator = tokenGenerator;
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        CustomUsernamePasswordAuthenticationToken customAuthenticationToken =
                (CustomUsernamePasswordAuthenticationToken) authentication;

        org.springframework.security.core.userdetails.UserDetails userDetails;
        try {
            userDetails = this.userDetailsService.loadUserByUsername(customAuthenticationToken.getUsername());
        } catch (org.springframework.security.core.userdetails.UsernameNotFoundException e) {
            throw new org.springframework.security.oauth2.core.OAuth2AuthenticationException(
                    new org.springframework.security.oauth2.core.OAuth2Error(
                            org.springframework.security.oauth2.core.OAuth2ErrorCodes.INVALID_GRANT,
                            "未找到用户信息",
                            null
                    )
            );
        }
        if (userDetails == null) {
            throw new org.springframework.security.oauth2.core.OAuth2AuthenticationException(
                    new org.springframework.security.oauth2.core.OAuth2Error(
                            org.springframework.security.oauth2.core.OAuth2ErrorCodes.INVALID_GRANT,
                            "用户信息取得错误",
                            null
                    )
            );
        }

        return new TokenBuilder(
                this.authorizationService,
                this.tokenGenerator,
                this.passwordEncoder
        ).build(userDetails,
                customAuthenticationToken.getPassword(),
                customAuthenticationToken,
                customAuthenticationToken.getScopes());
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return CustomUsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
