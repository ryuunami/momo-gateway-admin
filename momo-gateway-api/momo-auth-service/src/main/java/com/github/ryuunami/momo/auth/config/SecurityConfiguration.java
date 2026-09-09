package com.github.ryuunami.momo.auth.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.github.ryuunami.momo.auth.config.provide.OAuth2ConfigurerUtils;
import com.github.ryuunami.momo.auth.config.provide.StatelessOidcUserInfoAuthenticationProvider;
import com.github.ryuunami.momo.auth.config.provide.password.CustomUsernamePasswordAuthenticationConverter;
import com.github.ryuunami.momo.auth.config.provide.password.CustomUsernamePasswordAuthenticationProvider;
import com.github.ryuunami.momo.auth.model.UserInfo;
import com.github.ryuunami.momo.auth.service.UserInfoService;
import com.github.ryuunami.momo.model.entity.RoleEntity;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.jackson.SecurityJacksonModules;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.oidc.authentication.OidcUserInfoAuthenticationContext;
import org.springframework.security.oauth2.server.authorization.oidc.authentication.OidcUserInfoAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.token.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.net.URI;
import java.security.KeyStore;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.springframework.security.config.Customizer.withDefaults;

/**
 * 认证服务器安全配置
 *
 * @author ryuunami
 */
@Configuration
@RequiredArgsConstructor
@EnableWebSecurity
public class SecurityConfiguration {

    private final UserDetailsService userDetailsService;

    private final UserInfoService userInfoService;


    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http)
            throws Exception {
        OAuth2AuthorizationServerConfigurer authorizationServerConfigurer =
                new OAuth2AuthorizationServerConfigurer();
        RequestMatcher endpointsMatcher = authorizationServerConfigurer
                .getEndpointsMatcher();
        // 对应userInfoEndpoint访问的返回结果
        Function<OidcUserInfoAuthenticationContext, OidcUserInfo> userInfoMapper = (context) -> {
            OidcUserInfoAuthenticationToken authentication = context.getAuthentication();
            JwtAuthenticationToken principal = (JwtAuthenticationToken) authentication.getPrincipal();
            return ((CustomUserDetailsService) userDetailsService).buildUserInfo(principal.getToken().getClaims());
        };
        authorizationServerConfigurer
                .tokenEndpoint(tokenEndpoint -> tokenEndpoint
                        // 密码模式认证
                        .accessTokenRequestConverter(new CustomUsernamePasswordAuthenticationConverter())
                        .authenticationProvider(new CustomUsernamePasswordAuthenticationProvider(
                                OAuth2ConfigurerUtils.getAuthorizationService(http),
                                OAuth2ConfigurerUtils.getTokenGenerator(http),
                                userDetailsService,
                                passwordEncoder()))
                        .errorResponseHandler(authenticationFailureHandler())
                )
                .oidc(oidc -> oidc.userInfoEndpoint(userInfo -> userInfo
                        .userInfoMapper(userInfoMapper)
                        .authenticationProvider(new StatelessOidcUserInfoAuthenticationProvider(userInfoMapper))
                )
                        .clientRegistrationEndpoint(clientRegistrationEndpoint -> { // 客户端读取、注册端点
                        }));
        http.securityMatcher(endpointsMatcher)
                .authorizeHttpRequests((authorize) -> authorize
                        .anyRequest().authenticated()
                )
                .csrf(csrf -> csrf.ignoringRequestMatchers(endpointsMatcher))
                .oauth2ResourceServer((oauth2) -> oauth2.jwt(withDefaults()))
                .exceptionHandling((exceptions) -> exceptions
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint("/login"),
                                new MediaTypeRequestMatcher(MediaType.TEXT_HTML)
                        )
                ).with(authorizationServerConfigurer, withDefaults());

        return http.build();
    }

    /**
     * 系统管理 REST API 资源服务器过滤器链
     */
    @Bean
    @Order(2)
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http)
            throws Exception {
        http.securityMatcher("/api/**")
                .authorizeHttpRequests((authorize) -> authorize
                        .requestMatchers("/api/public/**").permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer((oauth2) -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                        .authenticationEntryPoint(apiAuthenticationEntryPoint())
                        .accessDeniedHandler(CustomAccessDeniedHandler())
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.disable());

        return http.build();
    }

    @Bean
    @Order(3)
    public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http)
            throws Exception {
        // 匹配 API、AJAX、JSON 请求或带有 Authorization Header 的请求，避免被 302 重定向到登录页
        RequestMatcher apiMatcher = new OrRequestMatcher(
                new MediaTypeRequestMatcher(MediaType.APPLICATION_JSON),
                new MediaTypeRequestMatcher(MediaType.APPLICATION_PROBLEM_JSON),
                request -> request.getHeader("Authorization") != null,
                request -> "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))
        );

        http.authorizeHttpRequests((authorize) -> authorize
                        .requestMatchers(
                                "/login",
                                "/error",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/swagger-resources/**",
                                "/webjars/**",
                                "/**/*.js",
                                "/**/*.css",
                                "/**/*.html",
                                "/**/*.png",
                                "/**/*.jpg",
                                "/**/*.ico"
                        )
                        .permitAll()
                        .anyRequest().authenticated()
                )
                // Form login handles the redirect to the login page from the
                // authorization server filter chain
                .formLogin(form -> {
                    form.loginPage("/login")
                            .loginProcessingUrl("/login");
                })
                .exceptionHandling(exceptions -> exceptions
                        .defaultAuthenticationEntryPointFor(apiAuthenticationEntryPoint(), apiMatcher)
                        .accessDeniedHandler(CustomAccessDeniedHandler())
                );
        return http.build();
    }

    /**
     * 自定义 JWT 权限转换器，提取 authorities 声明中的权限集合
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        // 设置从哪个 claim 提取权限信息（对应 tokenCustomizer 中放入的 authorities）
        grantedAuthoritiesConverter.setAuthoritiesClaimName("authorities");
        // 权限不加默认的 SCOPE_ 前缀
        grantedAuthoritiesConverter.setAuthorityPrefix("");

        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);
        return jwtAuthenticationConverter;
    }

    /**
     * API 认证失败（401 / 未携带有效Token）响应入口点
     */
    @Bean
    public AuthenticationEntryPoint apiAuthenticationEntryPoint() {
        ObjectMapper objectMapper = new ObjectMapper();
        return (request, response, authException) -> {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("utf-8");
            response.setHeader("content-type", MediaType.APPLICATION_PROBLEM_JSON_VALUE);

            ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.UNAUTHORIZED);
            problemDetail.setTitle("权限认证错误");
            problemDetail.setDetail(authException.getMessage() != null ? authException.getMessage() : "无效或已过期的访问令牌");
            problemDetail.setInstance(URI.create(request.getRequestURI()));

            response.getWriter().println(objectMapper.writeValueAsString(problemDetail));
        };
    }

    @Bean
    public RegisteredClientRepository registeredClientRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcRegisteredClientRepository(jdbcTemplate);
    }

    /**
     * 令牌的发放记录（持久化到 Redis，按 Refresh Token 的 TTL 自动过期）
     *
     * @param redisTemplate Redis 操作模板
     * @return 授权服务
     */
    @Bean
    public OAuth2AuthorizationService auth2AuthorizationService(
            StringRedisTemplate redisTemplate,
            RegisteredClientRepository registeredClientRepository) {
        ClassLoader classLoader = SecurityConfiguration.class.getClassLoader();
        BasicPolymorphicTypeValidator.Builder typeValidatorBuilder = BasicPolymorphicTypeValidator.builder()
                .allowIfBaseType(Object.class)
                .allowIfSubType("com.github.ryuunami.momo")
                .allowIfSubType("org.springframework.security")
                .allowIfSubType("java.util")
                .allowIfSubType("java.lang")
                .allowIfSubType("java.time");

        JsonMapper jsonMapper = JsonMapper.builder()
                .addModules(SecurityJacksonModules.getModules(classLoader, typeValidatorBuilder))
                .build();

        return new RedisOAuth2AuthorizationService(redisTemplate, registeredClientRepository, jsonMapper);
    }

//    /**
//     * 把资源拥有者授权确认操作保存到数据库
//     * 资源拥有者（Resource Owner）对客户端的授权记录
//     *
//     * @param jdbcTemplate               操作数据库
//     * @param registeredClientRepository 客户端仓库
//     * @return
//     */
//    @Bean
//    public OAuth2AuthorizationConsentService auth2AuthorizationConsentService(
//            JdbcTemplate jdbcTemplate,
//            RegisteredClientRepository registeredClientRepository) {
//        return new JdbcOAuth2AuthorizationConsentService(jdbcTemplate, registeredClientRepository);
//    }


    @Bean
    @SneakyThrows
    public JWKSource<SecurityContext> jwkSource() {
        // 生成私钥，所有提示liu
        // keytool -genkeypair -alias ym_alias -keyalg RSA -keysize 2048 -keystore ym_oauth2.jks -validity 365 -keypass ym_pass -storepass ym_pass
        // 查看信息，需要输入storepass
        // keytool -list -keystore ym_oauth2.jks
        // 导出公钥，需要输入storepass
        // keytool -list -rfc --keystore ym_oauth2.jks | openssl x509 -inform pem -pubkey
        ClassPathResource resource = new ClassPathResource("oauth2.jks");
        KeyStore jks = KeyStore.getInstance("jks");
        String pass = "ym_pass";
        char[] pem = pass.toCharArray();
        jks.load(resource.getInputStream(), pem);

        RSAKey rsaKey = RSAKey.load(jks, "ym_alias", pem);

        JWKSet jwkSet = new JWKSet(rsaKey);
        return new ImmutableJWKSet<>(jwkSet);
    }

    @Bean
    public JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource) {
        return OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource);
    }

    @Bean
    public AuthorizationServerSettings authorizationServerSettings() {
        return AuthorizationServerSettings.builder().build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        String encodingId = "bcrypt";
        Map<String, PasswordEncoder> encoders = new HashMap<>();
        encoders.put(encodingId, new BCryptPasswordEncoder());
        encoders.put("noop", NoOpPasswordEncoder.getInstance());
        return new DelegatingPasswordEncoder(encodingId, encoders);

    }

    @Bean
    public JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(jwkSource());
    }

    @Bean
    public OAuth2TokenGenerator<?> tokenGenerator() {
        JwtGenerator jwtGenerator = new JwtGenerator(jwtEncoder());
        jwtGenerator.setJwtCustomizer(tokenCustomizer());
        OAuth2AccessTokenGenerator accessTokenGenerator = new OAuth2AccessTokenGenerator();
        OAuth2RefreshTokenGenerator refreshTokenGenerator = new OAuth2RefreshTokenGenerator();
        return new DelegatingOAuth2TokenGenerator(
                jwtGenerator, accessTokenGenerator, refreshTokenGenerator);
    }


    @Bean
    public OAuth2TokenCustomizer<JwtEncodingContext> tokenCustomizer() {
        return (context) -> {
            Authentication principal = context.getPrincipal();
            // 取得用户、机构、权限信息

            if (OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())) {

                UserInfo userinfo = (UserInfo) principal.getPrincipal();
                // 提取用户的权限集合（GrantedAuthority 转换为 String 列表）
                Set<String> authorities = userinfo == null ? Collections.emptySet() :
                        userinfo.getAuthorities().stream()
                                .map(GrantedAuthority::getAuthority)
                                .collect(Collectors.toSet());
                // 如果scope中有authority，则带上权限信息，如果scope中有role，则带上角色信息
                context.getClaims().claims((claims) -> {
                    claims.put("id", userinfo.getUserId());
                    claims.put("realName", userinfo.getRealName());
                    claims.put("userName", userinfo.getUserId());
                    claims.put("orgId", userinfo.getOrg().getOrgId());
                    claims.put("orgName", userinfo.getOrg().getOrgCode());
                    claims.put("orgCode", userinfo.getOrg().getOrgCode());
                    claims.put("authorities", authorities);
                });
            }
//            if (OidcParameterNames.ID_TOKEN.equals(context.getTokenType().getValue())) {
//                context.getClaims().claims(claims -> {
//                    claims.put("id", userinfo.getUserId());
//                    claims.put("realName", userinfo.getRealName());
//                    claims.put("organ", userinfo.getOrgan());
//                    if (userinfo.getAuthorities() != null && !userinfo.getAuthorities().isEmpty()) {
//                        claims.put("authority", userinfo.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.joining(",")));
//                    }
//                    if (StringUtils.hasText(userinfo.getRoles())) {
//                        claims.put("role", userinfo.getRoles());
//                    }
//                });
//            }
        };
    }


    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        return new CustomAuthenticationFailureHandler();
    }

    @Bean
    AccessDeniedHandler CustomAccessDeniedHandler() {
        return new CustomAccessDeniedHandler();
    }


}
