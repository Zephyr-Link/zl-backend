package com.zl.security.config;

import com.zl.security.controller.LoginController;
import com.zl.security.controller.UserController;
import com.zl.security.service.impl.AuthTokenServiceImpl;
import com.zl.security.service.impl.EmailServiceImpl;
import com.zl.security.service.impl.LoginAttemptServiceImpl;
import com.zl.security.service.impl.LoginServiceImpl;
import com.zl.security.service.impl.ResourceServiceImpl;
import com.zl.security.service.impl.RoleServiceImpl;
import com.zl.security.service.impl.UserDetailsServiceImpl;
import com.zl.security.service.impl.UserServiceImpl;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * 业务安全模块自动配置
 * 统一注册用户/角色/资源/登录/邮件等业务服务与控制器，
 * 遵循 SPI 单一 Bean 约定，使本模块无需组件扫描即可生效。
 *
 * @Author GuihaoLv
 */
@AutoConfiguration
@AutoConfigureBefore(UserDetailsServiceAutoConfiguration.class)
public class SecurityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public UserServiceImpl userService() {
        return new UserServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public UserDetailsServiceImpl userDetailsService() {
        return new UserDetailsServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public RoleServiceImpl roleService() {
        return new RoleServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public ResourceServiceImpl resourceService() {
        return new ResourceServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public LoginServiceImpl loginService() {
        return new LoginServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public AuthTokenServiceImpl authTokenService() {
        return new AuthTokenServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public LoginAttemptServiceImpl loginAttemptService() {
        return new LoginAttemptServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public DefaultAdminInitializer defaultAdminInitializer() {
        return new DefaultAdminInitializer();
    }

    @Bean
    @ConditionalOnMissingBean
    public EmailServiceImpl emailService() {
        return new EmailServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public LoginController loginController() {
        return new LoginController();
    }

    @Bean
    @ConditionalOnMissingBean
    public UserController userController() {
        return new UserController();
    }
}