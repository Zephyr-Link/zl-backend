package com.zl.framework.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 数据访问配置属性
 */
@ConfigurationProperties(prefix = "zl.data")
@Data
public class DataProperties {

    private String mapperLocations = "classpath*:mapper/**/*.xml";

    private String typeAliasesPackage = "com.zl.**.domain";

    private long slowSqlThresholdMillis = 1000L;

    private boolean slowSqlEnabled = true;
}