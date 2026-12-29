package com.zl.agent.handler;

import com.zl.agent.advisor.MyLoggerAdvisor;
import com.zl.agent.chatMemory.ChatMessageMapper;
import com.zl.agent.chatMemory.MysqlBaseChatMemory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 智能体方法封装
 * 
 * @Author: GuihaoLv
 */
@Slf4j
public class AgentHandler {
        private final ChatClient chatClient;
        private static final String SYSTEM_PROPERTY = "你是ZL-Agent智能体";

        public AgentHandler(ChatModel dashscopeChatModel, ChatMessageMapper chatMessageMapper) {
                // 初始化基于MySQL的对话记忆
                ChatMemory chatMemory = new MysqlBaseChatMemory(chatMessageMapper);
                chatClient = ChatClient.builder(dashscopeChatModel)
                                .defaultSystem(SYSTEM_PROPERTY)
                                .defaultAdvisors(
                                                // 会话记忆
                                                MessageChatMemoryAdvisor.builder(chatMemory).build(),
                                                // 自定义日志 Advisor，可按需开启
                                                new MyLoggerAdvisor())
                                .build();
        }

        // record AgentHandler(String title, List<String> suggestions) {}

        /**
         * AI 基础对话（支持多轮对话记忆，SSE 流式传输）
         * 
         * @param message
         * @param chatId
         * @return
         */
        public Flux<String> doChatByStream(String message, String chatId) {
                return chatClient
                                .prompt()
                                .user(message)
                                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                                .stream()
                                .content();
        }

}