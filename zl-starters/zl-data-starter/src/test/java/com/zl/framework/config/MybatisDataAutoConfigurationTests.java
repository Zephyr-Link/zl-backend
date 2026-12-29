package com.zl.framework.config;

import com.zl.framework.plugin.SlowSqlInterceptor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 数据访问 Starter 上下文测试：
 * 验证慢 SQL 拦截器默认注册，且可通过 zl.data.slow-sql-enabled 关闭。
 */
class MybatisDataAutoConfigurationTests {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(MybatisDataAutoConfiguration.class));

    @Test
    void shouldRegisterSlowSqlInterceptorByDefault() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(SlowSqlInterceptor.class);
            assertThat(context).hasSingleBean(DataProperties.class);
        });
    }

    @Test
    void shouldDisableSlowSqlInterceptorWhenPropertyFalse() {
        contextRunner
                .withPropertyValues("zl.data.slow-sql-enabled=false")
                .run(context -> assertThat(context).doesNotHaveBean(SlowSqlInterceptor.class));
    }
}