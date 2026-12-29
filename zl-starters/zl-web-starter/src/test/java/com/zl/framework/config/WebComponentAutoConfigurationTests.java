package com.zl.framework.config;

import com.zl.framework.exception.GlobalExceptionHandler;
import com.zl.framework.manager.asyncTask.ShutdownManager;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Web 组件 Starter 上下文测试：
 * 验证优雅停机管理器与全局异常处理器在 Servlet Web 环境下注册。
 */
class WebComponentAutoConfigurationTests {

    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(WebComponentAutoConfiguration.class));

    @Test
    void shouldRegisterShutdownManagerAndGlobalExceptionHandler() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(ShutdownManager.class);
            assertThat(context).hasSingleBean(GlobalExceptionHandler.class);
        });
    }
}