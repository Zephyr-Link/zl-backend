package com.zl.common.properties;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * 忽略配置及跨域
 * 
 * @Author GuihaoLv
 */
@Data
@Validated
@ConfigurationProperties(prefix = "zl.framework.security")
public class SecurityConfigProperties {

    /**
     * 默认管理员初始密码（生产环境必须通过环境变量注入，禁止使用固定弱口令）
     */
    String defaultPassword;

    List<String> ignoreUrl = new ArrayList<>();

    List<String> origins = new ArrayList<>();

    String loginPage;

    // 令牌有效时间
    Integer accessTokenValiditySeconds = 3 * 24 * 3600;

    // 刷新令牌有效时间
    Integer refreshTokenValiditySeconds = 7 * 24 * 3600;
}