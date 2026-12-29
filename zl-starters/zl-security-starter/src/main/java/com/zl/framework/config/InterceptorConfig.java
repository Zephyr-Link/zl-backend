package com.zl.framework.config;

import com.zl.common.properties.SecurityConfigProperties;
import com.zl.framework.interceptor.UserTokenInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 拦截器配置（用户信息透传拦截器注册，原 WebConfig 职责）
 * @Author GuihaoLv
 */
@AutoConfiguration
public class InterceptorConfig implements WebMvcConfigurer {

    @Autowired
    private UserTokenInterceptor userTokenInterceptor;

    @Autowired
    private SecurityConfigProperties securityConfigProperties;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(userTokenInterceptor)
                .addPathPatterns("/**")
//                .excludePathPatterns("/web/login"); // 登录不拦截
                .excludePathPatterns(securityConfigProperties.getIgnoreUrl().toArray(new String[0]))
                .order(0);
    }
}