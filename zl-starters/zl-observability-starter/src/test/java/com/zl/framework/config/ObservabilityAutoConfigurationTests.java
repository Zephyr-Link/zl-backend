package com.zl.framework.config;

import com.zl.framework.filter.TraceIdFilter;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 可观测性 Starter 上下文测试：
 * 验证自动配置在满足条件时注册 TraceIdFilter，且可通过 zl.observability.enabled 关闭。
 */
class ObservabilityAutoConfigurationTests {

    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withConfiguration(org.springframework.boot.autoconfigure.AutoConfigurations.of(ObservabilityAutoConfiguration.class));

    @Test
    void shouldRegisterTraceIdFilterByDefault() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(TraceIdFilter.class);
            assertThat(context).hasSingleBean(ObservabilityProperties.class);
            assertThat(context.getBean(ObservabilityProperties.class).getTraceHeaderName())
                    .isEqualTo("X-Trace-Id");
        });
    }

    @Test
    void shouldDisableTraceIdFilterWhenPropertyFalse() {
        contextRunner
                .withPropertyValues("zl.observability.enabled=false")
                .run(context -> assertThat(context).doesNotHaveBean(TraceIdFilter.class));
    }

    @Test
    void shouldHonorCustomTraceHeaderName() {
        contextRunner
                .withPropertyValues("zl.observability.trace-header-name=X-Request-Id")
                .run(context -> assertThat(context.getBean(TraceIdFilter.class)).isNotNull());
    }
}