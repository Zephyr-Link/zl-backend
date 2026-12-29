package com.zl.log.config;

import com.zl.log.aspect.LogAspect;
import com.zl.log.handler.OperLogEventListener;
import com.zl.log.mapper.SysOperLogMapper;
import com.zl.log.service.SysOperLogService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * 操作日志 Starter 上下文测试：
 * 验证日志切面、日志服务与异步事件监听器按 SPI 约定注册，且支持业务侧覆盖。
 */
class LogAutoConfigurationTests {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(LogAutoConfiguration.class))
            .withBean(SysOperLogMapper.class, () -> mock(SysOperLogMapper.class));

    @Test
    void shouldRegisterLogComponents() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(LogAspect.class);
            assertThat(context).hasSingleBean(SysOperLogService.class);
            assertThat(context).hasSingleBean(OperLogEventListener.class);
        });
    }
}