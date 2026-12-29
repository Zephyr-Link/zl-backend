package com.zl.common.config;

import com.zl.common.properties.AliyunProperties;
import com.zl.common.properties.JwtProperties;
import com.zl.common.properties.MinIoProperties;
import com.zl.common.properties.SecurityConfigProperties;
import com.zl.common.utils.authUtils.JwtUtil;
import com.zl.common.utils.encrypUtils.BCryptPasswordEncoder;
import com.zl.common.utils.fileUtils.FileUtil;
import com.zl.common.utils.springUtils.SpringUtil;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * 公共能力自动配置
 * 统一注册公共工具类 Bean 与配置属性，遵循 SPI 单一 Bean 约定，
 * 使 zl-common 无需组件扫描即可被下游模块使用。
 *
 * @Author GuihaoLv
 */
@AutoConfiguration
@EnableConfigurationProperties({
        JwtProperties.class,
        AliyunProperties.class,
        SecurityConfigProperties.class,
        MinIoProperties.class
})
public class CommonAutoConfiguration {

    /**
     * Spring 工具类（BeanFactoryPostProcessor，需静态注册以便尽早生效）
     */
    @Bean
    @ConditionalOnMissingBean
    public static SpringUtil springUtil() {
        return new SpringUtil();
    }

    /**
     * JWT 令牌生成与解析工具
     */
    @Bean
    @ConditionalOnMissingBean
    public JwtUtil jwtUtil() {
        return new JwtUtil();
    }

    /**
     * 文件工具类
     */
    @Bean
    @ConditionalOnMissingBean
    public FileUtil fileUtil() {
        return new FileUtil();
    }

    /**
     * BCrypt 密码编码器（hutool 实现，与 Spring Security 的实现相互独立）
     */
    @Bean
    @ConditionalOnMissingBean
    public BCryptPasswordEncoder commonBCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }
}