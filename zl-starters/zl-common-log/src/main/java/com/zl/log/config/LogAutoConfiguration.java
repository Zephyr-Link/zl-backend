package com.zl.log.config;

import com.zl.log.aspect.LogAspect;
import com.zl.log.handler.OperLogEventListener;
import com.zl.log.service.SysOperLogService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;

/**
 * 操作日志自动配置
 * 统一注册日志切面、事件监听器与日志服务，遵循 SPI 单一 Bean 约定，允许业务侧自定义覆盖。
 */
@AutoConfiguration
public class LogAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public LogAspect logAspect(ApplicationEventPublisher applicationEventPublisher) {
        return new LogAspect(applicationEventPublisher);
    }

    @Bean
    @ConditionalOnMissingBean
    public SysOperLogService sysOperLogService() {
        return new SysOperLogService();
    }

    @Bean
    @ConditionalOnMissingBean
    public OperLogEventListener operLogEventListener(SysOperLogService sysOperLogService) {
        return new OperLogEventListener(sysOperLogService);
    }
}