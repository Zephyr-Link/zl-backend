package com.zl.agent.config;

import com.zl.agent.chatMemory.ChatMessageMapper;
import com.zl.agent.controller.AgentController;
import com.zl.agent.handler.AgentHandler;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * Agent 智能体自动配置
 * 统一注册智能体处理器、内置控制器与 MyBatis 会话记忆 Mapper，
 * 遵循 SPI 单一 Bean 约定，使本模块无需组件扫描即可生效。
 *
 * @Author GuihaoLv
 */
@AutoConfiguration
@ConditionalOnClass(ChatModel.class)
@MapperScan("com.zl.agent.chatMemory")
public class AgentAutoConfiguration {

    /**
     * 智能体处理器（按参数名精确匹配大模型 Bean）
     */
    @Bean
    @ConditionalOnMissingBean
    public AgentHandler agentHandler(ChatModel dashscopeChatModel, ChatMessageMapper chatMessageMapper) {
        return new AgentHandler(dashscopeChatModel, chatMessageMapper);
    }

    /**
     * 智能体内置控制器
     */
    @Bean
    @ConditionalOnMissingBean
    public AgentController agentController() {
        return new AgentController();
    }
}