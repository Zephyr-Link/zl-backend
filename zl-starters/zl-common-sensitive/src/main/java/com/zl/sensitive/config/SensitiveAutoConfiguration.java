package com.zl.sensitive.config;

import com.zl.sensitive.core.SensitiveService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * 数据脱敏自动配置
 */
@AutoConfiguration
@EnableConfigurationProperties(SensitiveProperties.class)
public class SensitiveAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public SensitiveService sensitiveService(SensitiveProperties properties) {
        return properties::isEnabled;
    }
}