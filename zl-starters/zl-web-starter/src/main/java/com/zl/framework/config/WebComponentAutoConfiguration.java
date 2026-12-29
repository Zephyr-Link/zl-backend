package com.zl.framework.config;

import com.zl.framework.exception.GlobalExceptionHandler;
import com.zl.framework.manager.asyncTask.ShutdownManager;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;

/**
 * Web 组件自动配置
 * 统一注册全局异常处理器与优雅停机管理器，
 * 遵循 SPI 单一 Bean 约定，使本 Starter 无需组件扫描即可生效。
 *
 * @Author GuihaoLv
 */
@AutoConfiguration
public class WebComponentAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ShutdownManager shutdownManager() {
        return new ShutdownManager();
    }

    @Bean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnMissingBean
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }
}