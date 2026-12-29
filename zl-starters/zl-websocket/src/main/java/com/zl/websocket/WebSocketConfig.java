package com.zl.websocket;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

/**
 * WebSocket 自动配置
 * 统一注册 ServerEndpointExporter 与 WebSocket 端点 Bean，
 * 遵循 SPI 单一 Bean 约定，使本模块无需组件扫描即可生效。
 *
 * @Author GuihaoLv
 */
@AutoConfiguration
@ConditionalOnClass(ServerEndpointExporter.class)
public class WebSocketConfig {

    /**
     * 创建并返回一个 ServerEndpointExporter 实例。
     * ServerEndpointExporter 用于自动注册使用了 @ServerEndpoint 注解的 WebSocket 端点。
     *
     * @return ServerEndpointExporter 实例
     */
    @Bean
    @ConditionalOnMissingBean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }

    /**
     * WebSocket 端点组件，注册为 Bean 供 ServerEndpointExporter 扫描。
     */
    @Bean
    @ConditionalOnMissingBean
    public WebSocketServer webSocketServer() {
        return new WebSocketServer();
    }
}