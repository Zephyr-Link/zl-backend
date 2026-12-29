package com.zl.idempotent.config;

import com.zl.idempotent.aspectj.RepeatSubmitAspect;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.redis.core.StringRedisTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * 幂等 Starter 上下文测试：
 * 验证在存在 StringRedisTemplate 时注册幂等切面与配置属性，且可通过 zl.idempotent.enabled 关闭。
 */
class IdempotentConfigTests {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(IdempotentConfig.class))
            .withBean(StringRedisTemplate.class, () -> mock(StringRedisTemplate.class));

    @Test
    void shouldRegisterRepeatSubmitAspectByDefault() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(RepeatSubmitAspect.class);
            assertThat(context).hasSingleBean(IdempotentProperties.class);
            assertThat(context.getBean(IdempotentProperties.class).isEnabled()).isTrue();
        });
    }

    @Test
    void shouldDisableWhenPropertyFalse() {
        contextRunner
                .withPropertyValues("zl.idempotent.enabled=false")
                .run(context -> assertThat(context).doesNotHaveBean(RepeatSubmitAspect.class));
    }
}