package com.zl.framework.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 可观测性配置属性
 */
@ConfigurationProperties(prefix = "zl.observability")
@Data
public class ObservabilityProperties {

    private boolean enabled = true;

    private String traceHeaderName = "X-Trace-Id";
}