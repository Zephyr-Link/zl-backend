package com.zl.rabbitmq.config;

import com.zl.rabbitmq.contoller.SendMessageController;
import com.zl.rabbitmq.listener.MessageListener;
import com.zl.rabbitmq.listener.MqListener;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.amqp.rabbit.annotation.RabbitListener;

/**
 * RabbitMQ 组件自动配置
 * 统一注册消息监听器与消息发送控制器，
 * 遵循 SPI 单一 Bean 约定，使本模块无需组件扫描即可生效。
 *
 * @Author GuihaoLv
 */
@AutoConfiguration
@ConditionalOnClass(RabbitListener.class)
public class RabbitComponentAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public MqListener mqListener() {
        return new MqListener();
    }

    @Bean
    @ConditionalOnMissingBean
    public MessageListener messageListener() {
        return new MessageListener();
    }

    @Bean
    @ConditionalOnMissingBean
    public SendMessageController sendMessageController() {
        return new SendMessageController();
    }
}