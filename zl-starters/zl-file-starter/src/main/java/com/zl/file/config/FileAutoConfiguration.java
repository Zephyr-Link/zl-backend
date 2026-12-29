package com.zl.file.config;

import com.zl.file.controller.CommonFileController;
import com.zl.common.properties.FileStorageProperties;
import com.zl.common.properties.MinIoProperties;
import com.zl.minio.api.CommonFileService;
import com.zl.minio.service.MinIoFileServiceImpl;
import io.minio.MinioClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * 文件存储 Starter 自动配置
 * 统一管理 MinIO 客户端、文件服务实现与内置 Controller 的生命周期，
 * 遵循 SPI 单一 Bean 约定：每个能力仅暴露单一核心 Bean，由本类统一注册。
 */
@AutoConfiguration
@EnableConfigurationProperties({
                FileStorageProperties.class,
                MinIoProperties.class
})
@ConditionalOnClass(CommonFileService.class)
public class FileAutoConfiguration {

        /**
         * 单一 MinIO 客户端 Bean，供文件服务实现复用
         */
        @Bean
        @ConditionalOnMissingBean
        public MinioClient minioClient(MinIoProperties minIoProperties) {
                return MinioClient.builder()
                                .endpoint(minIoProperties.getEndpoint())
                                .credentials(minIoProperties.getAccessKey(), minIoProperties.getSecretKey())
                                .build();
        }

        /**
         * 注入MinIO实现（当配置type=minio时）
         */
        @Bean
        @ConditionalOnProperty(prefix = "file.storage", name = "type", havingValue = "minio", matchIfMissing = false)
        @ConditionalOnMissingBean
        public CommonFileService minioFileService(MinIoProperties minIoProperties,
                        FileStorageProperties globalProperties,
                        MinioClient client) {
                return new MinIoFileServiceImpl(minIoProperties, globalProperties, client);
        }

        /**
         * 注入内置Controller（当启用且存在CommonFileService实现时）
         */
        @Bean
        @ConditionalOnProperty(prefix = "file.storage", name = "controllerEnabled", havingValue = "true", matchIfMissing = true)
        @ConditionalOnBean(CommonFileService.class)
        @ConditionalOnMissingBean
        public CommonFileController commonFileController(CommonFileService fileService) {
                return new CommonFileController(fileService);
        }
}