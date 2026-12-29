package com.zl.common.properties;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * JWT Properties
 * 
 * @Author GuihaoLv
 */
@Data
@Validated
@ConfigurationProperties(prefix = "zl.token")
public class JwtProperties {
    /** 令牌密钥：必填，长度不低于 32 字节，未配置时启动失败（secure by default） */
    @NotBlank(message = "zl.token.secret 不能为空，请通过环境变量 ZL_JWT_SECRET 注入")
    private String secret;
    /** access token 有效期（毫秒） */
    @Min(value = 1, message = "zl.token.expireTime 必须大于 0")
    private long expireTime;
    /** 请求头名称 */
    private String header = "Authorization";
    /** JWT 签发方（issuer），解析时校验防止令牌被挪用到其它系统 */
    private String issuer = "zl";
    /** refresh token 有效期（毫秒），默认 7 天 */
    private long refreshExpireTime = 7L * 24 * 3600 * 1000;

}