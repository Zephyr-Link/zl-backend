package com.zl.idempotent.config;

import com.zl.common.constant.GlobalConstants;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * 幂等能力配置属性。
 *
 * @Author GuihaoLv
 */
@Data
@Validated
@ConfigurationProperties(prefix = "zl.idempotent")
public class IdempotentProperties {

    /** 幂等能力总开关，默认开启 */
    private boolean enabled = true;

    /** 防重提交 Redis key 前缀，默认沿用全局约定 */
    private String keyPrefix = GlobalConstants.REPEAT_SUBMIT_KEY;
}