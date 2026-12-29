package com.zl.framework.config;

import com.zl.common.properties.SecurityConfigProperties;
import com.zl.framework.filter.JwtAuthenticationFilter;
import com.zl.framework.security.RestAccessDeniedHandler;
import com.zl.framework.security.RestAuthenticationEntryPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * 权限核心配置类
 * @Author GuihaoLv
 */
@AutoConfiguration
@EnableWebSecurity
@ConditionalOnClass(SecurityFilterChain.class)
@AutoConfigureBefore(SecurityAutoConfiguration.class)
@EnableConfigurationProperties(SecurityConfigProperties.class)
@EnableMethodSecurity // 启用方法级权限控制（@PreAuthorize 等注解生效）
public class SecurityConfig {

    @Autowired
    private SecurityConfigProperties securityConfigProperties;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private RestAuthenticationEntryPoint restAuthenticationEntryPoint;

    @Autowired
    private RestAccessDeniedHandler restAccessDeniedHandler;

    /**
     * 核心安全过滤链配置
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        List<String> ignoreUrl = securityConfigProperties.getIgnoreUrl();
        http
                .securityMatcher("/**")
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // JWT过滤器：置于 UsernamePasswordAuthenticationFilter 之前，完成身份识别
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(authorize -> authorize
                        // 无需认证的接口，直接放行
                        .requestMatchers(ignoreUrl.toArray(new String[0]))
                        .permitAll()
                        // 其他所有请求必须携带有效凭证（匿名请求返回 401）
                        .anyRequest()
                        .authenticated()
                )
                // 未认证 / 无权限 统一返回 Result JSON
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(restAuthenticationEntryPoint)
                        .accessDeniedHandler(restAccessDeniedHandler)
                )
                // 前后端分离项目，无会话状态，无需CSRF保护
                .csrf(csrf -> csrf.disable())
                // 无状态会话
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .headers(headers -> headers
                        .cacheControl(cache -> cache.disable())
                );

        return http.build();
    }

    /**
     * 跨域配置源：允许的来源由 zl.framework.security.origins 配置，未配置时拒绝跨域携带凭证
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        List<String> origins = securityConfigProperties.getOrigins();
        if (origins != null && !origins.isEmpty()) {
            // 使用明确来源 + allowCredentials，禁止任意源携带凭证
            origins.forEach(configuration::addAllowedOriginPattern);
        }
        configuration.addAllowedMethod("*");
        configuration.addAllowedHeader("*");
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * 认证管理器（用于用户账号密码登录认证）
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    /**
     * BCrypt密码编码器（用于密码加密与校验）
     */
    @Bean
    public BCryptPasswordEncoder bcryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }
}