package com.zl.framework.config;

import com.zl.framework.plugin.SlowSqlInterceptor;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass({SqlSessionFactory.class, Interceptor.class})
@EnableConfigurationProperties(DataProperties.class)
public class MybatisDataAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "zl.data", name = "slow-sql-enabled", havingValue = "true", matchIfMissing = true)
    public SlowSqlInterceptor slowSqlInterceptor(DataProperties properties) {
        return new SlowSqlInterceptor(properties);
    }
}