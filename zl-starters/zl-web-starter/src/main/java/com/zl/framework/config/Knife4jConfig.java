package com.zl.framework.config;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;

 /**
 * Knife4j 配置类
 * @Author GuihaoLv
 */
@AutoConfiguration
@ConditionalOnClass(OpenAPI.class)
public class Knife4jConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("智领软件公司基础系统后端接口")
                        .version("1.0.0")
                        .description("后端接口文档"));
    }

}