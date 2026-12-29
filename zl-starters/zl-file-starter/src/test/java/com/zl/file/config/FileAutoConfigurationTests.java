package com.zl.file.config;

import com.zl.file.controller.CommonFileController;
import com.zl.minio.api.CommonFileService;
import io.minio.MinioClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 文件存储 Starter 上下文测试：
 * 验证 MinIO 客户端默认注册、服务实现按 file.storage.type 条件装配、内置 Controller 开关行为。
 */
class FileAutoConfigurationTests {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(FileAutoConfiguration.class))
            .withPropertyValues(
                    "zl.minio.endpoint=http://localhost:9000",
                    "zl.minio.access-key=minioadmin",
                    "zl.minio.secret-key=minioadmin",
                    "zl.minio.bucket-name=test");

    @Test
    void shouldRegisterMinioClientOnlyByDefault() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(MinioClient.class);
            assertThat(context).doesNotHaveBean(CommonFileService.class);
            assertThat(context).doesNotHaveBean(CommonFileController.class);
        });
    }

    @Test
    void shouldRegisterMinioServiceWhenTypeMinio() {
        contextRunner
                .withPropertyValues("file.storage.type=minio")
                .run(context -> {
                    assertThat(context).hasSingleBean(CommonFileService.class);
                    assertThat(context).hasSingleBean(CommonFileController.class);
                });
    }

    @Test
    void shouldNotRegisterControllerWhenDisabled() {
        contextRunner
                .withPropertyValues("file.storage.type=minio", "file.storage.controllerEnabled=false")
                .run(context -> {
                    assertThat(context).hasSingleBean(CommonFileService.class);
                    assertThat(context).doesNotHaveBean(CommonFileController.class);
                });
    }
}