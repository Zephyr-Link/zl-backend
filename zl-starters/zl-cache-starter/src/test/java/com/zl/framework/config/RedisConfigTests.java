package com.zl.framework.config;

import com.zl.framework.aspect.RateLimiterAspect;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 缓存 Starter 上下文测试：
 * 验证 Redis 配置默认注册限流切面与限流 Lua 脚本，且可通过 zl.ratelimit.enabled 关闭。
 */
class RedisConfigTests {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(RedisConfig.class))
            .withPropertyValues(
                    "spring.data.redis.host=localhost",
                    "spring.data.redis.port=6379",
                    "spring.data.redis.database=0");

    @Test
    void shouldRegisterRateLimiterAspectByDefault() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(RateLimiterAspect.class);
            assertThat(context).hasBean("limitScript");
        });
    }

    @Test
    void shouldDisableRateLimiterWhenPropertyFalse() {
        contextRunner
                .withPropertyValues("zl.ratelimit.enabled=false")
                .run(context -> assertThat(context).doesNotHaveBean(RateLimiterAspect.class));
    }
}