package com.zl.sensitive.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 数据脱敏配置属性
 */
@ConfigurationProperties(prefix = "zl.sensitive")
@Data
public class SensitiveProperties {

    private boolean enabled = false;
}