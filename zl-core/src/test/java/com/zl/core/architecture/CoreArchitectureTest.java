package com.zl.core.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * zl-core 零依赖核心层架构约束。
 *
 * <p>核心层是整条脚手架依赖链的最底层，只允许依赖 JDK 与自身包，
 * 禁止引入任何 Web / Security / DB / AI 框架及第三方 SDK，
 * 从而保证核心契约可被任意环境（服务端、批处理、单测、SDK 分发）安全复用。</p>
 */
public class CoreArchitectureTest {

    private final JavaClasses classes = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("com.zl");

    /**
     * 硬性规则：核心层只能依赖 JDK 与自身包（以及编译期注解 lombok）。
     */
    @Test
    void core_should_only_depend_on_jdk_and_self() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.zl..")
                .should().dependOnClassesThat()
                .resideOutsideOfPackages("java..", "javax..", "jakarta..", "lombok..", "com.zl..");
        rule.check(classes);
    }

    /**
     * 禁止依赖 Spring Web / Security。
     */
    @Test
    void core_should_not_depend_on_spring_web_or_security() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.zl..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("org.springframework.web..", "org.springframework.security..");
        rule.check(classes);
    }

    /**
     * 禁止依赖 MyBatis / MyBatis-Plus 等持久层框架。
     */
    @Test
    void core_should_not_depend_on_mybatis() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.zl..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("org.mybatis..", "com.baomidou..");
        rule.check(classes);
    }

    /**
     * 禁止依赖任何第三方 SDK（工具类 / 序列化 / 存储 / AI / 文档等）。
     */
    @Test
    void core_should_not_depend_on_third_party_sdk() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.zl..")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "cn.hutool..",
                        "com.alibaba..",
                        "com.fasterxml..",
                        "dev.langchain4j..",
                        "org.springframework.ai..",
                        "io.minio..",
                        "org.redisson..",
                        "com.github.pagehelper..",
                        "org.apache.commons..",
                        "org.apache.poi..",
                        "com.github.oshi..",
                        "com.github.benmanes.."
                );
        rule.check(classes);
    }
}