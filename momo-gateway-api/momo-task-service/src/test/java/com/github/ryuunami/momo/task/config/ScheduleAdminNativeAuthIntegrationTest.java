package com.github.ryuunami.momo.task.config;

import com.github.kagkarlsson.scheduler.serializer.Jackson3Serializer;
import io.github.ryuunami.schedule.core.security.ScheduleAdminAuthFilter;
import io.github.ryuunami.schedule.core.security.ScheduleAdminAuthMode;
import io.github.ryuunami.schedule.core.security.ScheduleAdminAuthService;
import io.github.ryuunami.schedule.core.security.ScheduleAdminExternalAuthenticator;
import io.github.ryuunami.schedule.core.web.ScheduleAdminAuthController;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 端到端过滤链验证：确认 momo-task-service 的 SecurityConfiguration（OAuth2 JWT）
 * 与 schedule-admin 0.0.3 原生 HYBRID 模式 + 默认 Servlet Principal SPI 协同工作正常。
 */
@ExtendWith(SpringExtension.class)
@WebAppConfiguration
@ContextConfiguration(classes = {
        SecurityConfiguration.class,
        ScheduleAdminNativeAuthIntegrationTest.TestConfig.class
})
class ScheduleAdminNativeAuthIntegrationTest {

    @Configuration
    @EnableWebMvc
    static class TestConfig {

        @Bean
        JwtDecoder jwtDecoder() {
            return token -> {
                if ("valid-momo-jwt".equals(token)) {
                    return new Jwt(
                            token,
                            Instant.now(),
                            Instant.now().plusSeconds(3600),
                            Map.of("alg", "RS256"),
                            Map.of("sub", "zhangsan", "realName", "张三")
                    );
                }
                throw new BadJwtException("Invalid or expired JWT");
            };
        }

        @Bean
        ScheduleAdminAuthService scheduleAdminAuthService() {
            JsonMapper mapper = Jackson3Serializer.getDefaultJsonMapper();
            return new ScheduleAdminAuthService(
                    true, "admin", "secret-123", Duration.ofHours(1), true, mapper);
        }

        @Bean
        ScheduleAdminAuthController scheduleAdminAuthController(ScheduleAdminAuthService authService) {
            return new ScheduleAdminAuthController(authService, "Momo 任务调度中心", "0.0.3");
        }
    }

    @Autowired
    private WebApplicationContext context;

    @Autowired
    @Qualifier("springSecurityFilterChain")
    private Filter springSecurityFilterChain;

    @Autowired
    private ScheduleAdminAuthService authService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ScheduleAdminAuthFilter scheduleAdminFilter = new ScheduleAdminAuthFilter(
                authService,
                "/schedule-admin",
                Jackson3Serializer.getDefaultJsonMapper(),
                ScheduleAdminAuthMode.HYBRID,
                ScheduleAdminExternalAuthenticator.servletPrincipal()
        );
        // 严格模拟运行态顺序：先 Spring Security（-100），再 schedule-admin 0.0.3 Filter（默认 0）
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(springSecurityFilterChain, scheduleAdminFilter)
                .build();
    }

    @Test
    void shouldAuthenticateWithOAuth2JwtAndPropagateUsername() throws Exception {
        mockMvc.perform(get("/schedule-admin/api/auth/me")
                        .header("Authorization", "Bearer valid-momo-jwt"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.accessKey").value("zhangsan"));
    }

    @Test
    void shouldReturn401WhenOAuth2JwtExpiredOrInvalid() throws Exception {
        mockMvc.perform(get("/schedule-admin/api/auth/me")
                        .header("Authorization", "Bearer expired-or-bad-jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn401WhenAnonymousWithoutAnyCredentials() throws Exception {
        mockMvc.perform(get("/schedule-admin/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    void shouldFallbackToStandaloneScheduleTokenInHybridMode() throws Exception {
        String scheduleToken = authService.login("admin", "secret-123").token();
        mockMvc.perform(get("/schedule-admin/api/auth/me")
                        .header(ScheduleAdminAuthFilter.TOKEN_HEADER, scheduleToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.accessKey").value("admin"));
    }
}
