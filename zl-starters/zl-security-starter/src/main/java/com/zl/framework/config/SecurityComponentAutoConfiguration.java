package com.zl.framework.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zl.common.utils.authUtils.JwtUtil;
import com.zl.framework.filter.JwtAuthenticationFilter;
import com.zl.framework.interceptor.UserTokenInterceptor;
import com.zl.framework.security.RestAccessDeniedHandler;
import com.zl.framework.security.RestAuthenticationEntryPoint;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 权限组件自动配置
 * 统一注册 JWT 过滤器、用户信息透传拦截器与统一 401/403 处理器，
 * 遵循 SPI 单一 Bean 约定，使本 Starter 无需组件扫描即可生效。
 *
 * @Author GuihaoLv
 */
@AutoConfiguration
public class SecurityComponentAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public JwtAuthenticationFilter jwtAuthenticationFilter(StringRedisTemplate stringRedisTemplate, JwtUtil jwtUtil) {
        return new JwtAuthenticationFilter(stringRedisTemplate, jwtUtil);
    }

    @Bean
    @ConditionalOnMissingBean
    public UserTokenInterceptor userTokenInterceptor() {
        return new UserTokenInterceptor();
    }

    @Bean
    @ConditionalOnMissingBean
    public RestAuthenticationEntryPoint restAuthenticationEntryPoint(ObjectMapper objectMapper) {
        return new RestAuthenticationEntryPoint(objectMapper);
    }

    @Bean
    @ConditionalOnMissingBean
    public RestAccessDeniedHandler restAccessDeniedHandler(ObjectMapper objectMapper) {
        return new RestAccessDeniedHandler(objectMapper);
    }
}