package com.zl.sensitive.config;

import com.zl.sensitive.core.SensitiveService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 数据脱敏 Starter 上下文测试：
 * 验证自动配置注册 SensitiveService，且默认开关为关闭。
 */
class SensitiveAutoConfigurationTests {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(org.springframework.boot.autoconfigure.AutoConfigurations.of(SensitiveAutoConfiguration.class));

    @Test
    void shouldRegisterSensitiveServiceWithDefaultDisabled() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(SensitiveService.class);
            assertThat(context).hasSingleBean(SensitiveProperties.class);
            assertThat(context.getBean(SensitiveProperties.class).isEnabled()).isFalse();
        });
    }

    @Test
    void shouldEnableSensitiveServiceWhenPropertyTrue() {
        contextRunner
                .withPropertyValues("zl.sensitive.enabled=true")
                .run(context -> assertThat(context.getBean(SensitiveProperties.class).isEnabled()).isTrue());
    }
}