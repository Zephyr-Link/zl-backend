package com.zl.framework.security;

import com.zl.common.properties.JwtProperties;
import com.zl.common.result.Result;
import com.zl.common.utils.authUtils.JwtUtil;
import com.zl.framework.config.SecurityComponentAutoConfiguration;
import com.zl.framework.config.SecurityConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
@Import({SecurityConfig.class, SecurityComponentAutoConfiguration.class, SecurityRegressionTest.TestController.class})
class SecurityRegressionTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @MockitoBean
    private StringRedisTemplate stringRedisTemplate;

    private final ValueOperations<String, String> valueOperations = mock(ValueOperations.class);

    @BeforeEach
    void setUpRedis() {
        lenient().when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        lenient().when(stringRedisTemplate.hasKey(anyString())).thenReturn(false);
    }

    private String token(String... authorities) {
        return jwtUtil.generateToken("1", "admin", "jti-test", 0L, List.of(authorities), 3600_000L);
    }

    @Test
    void unauthorizedWithoutToken() throws Exception {
        mockMvc.perform(get("/api/user/info"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(20001))
                .andExpect(jsonPath("$.message").value("未认证"));
    }

    @Test
    void accessWithValidToken() throws Exception {
        mockMvc.perform(get("/api/user/info").header("Authorization", "Bearer " + token("ROLE_USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void forbiddenWithoutAdminRole() throws Exception {
        mockMvc.perform(get("/api/admin/info").header("Authorization", "Bearer " + token("ROLE_USER")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(20002))
                .andExpect(jsonPath("$.message").value("无权限"));
    }

    @Test
    void accessWithAnyRole() throws Exception {
        mockMvc.perform(get("/api/common/info").header("Authorization", "Bearer " + token("ROLE_USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void blacklistedTokenAfterLogout() throws Exception {
        String jti = "jti-blacklisted";
        String jwt = jwtUtil.generateToken("1", "admin", jti, 0L, List.of("ROLE_USER"), 3600_000L);
        lenient().when(stringRedisTemplate.hasKey("zl:auth:jti:" + jti)).thenReturn(true);

        mockMvc.perform(get("/api/user/info").header("Authorization", "Bearer " + jwt))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidRequestRejected() throws Exception {
        mockMvc.perform(post("/api/user/validate")
                        .header("Authorization", "Bearer " + token("ROLE_USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @SpringBootConfiguration
    static class TestApplication {
    }

    @TestConfiguration
    static class SecurityTestConfiguration {

        @Bean
        JwtProperties jwtProperties() {
            JwtProperties properties = new JwtProperties();
            properties.setSecret("zl-security-test-secret-0123456789abcdef");
            properties.setExpireTime(3600_000L);
            properties.setHeader("Authorization");
            properties.setIssuer("zl");
            properties.setRefreshExpireTime(7L * 24 * 3600 * 1000);
            return properties;
        }

        @Bean
        JwtUtil jwtUtil() {
            return new JwtUtil();
        }
    }

    @RestController
    static class TestController {

        @GetMapping("/api/user/info")
        Result<String> userInfo() {
            return Result.success("ok");
        }

        @GetMapping("/api/admin/info")
        @PreAuthorize("hasRole('ADMIN')")
        Result<String> adminInfo() {
            return Result.success("admin");
        }

        @GetMapping("/api/common/info")
        @PreAuthorize("hasAnyRole('ADMIN','USER')")
        Result<String> commonInfo() {
            return Result.success("common");
        }

        @PostMapping("/api/user/validate")
        Result<String> validate(@Valid @RequestBody TestDto dto) {
            return Result.success(dto.getName());
        }
    }

    static class TestDto {

        @NotBlank
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}