package com.zl.agent.chatMemory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.context.annotation.Lazy;
import java.util.ArrayList;
import java.util.List;

/**
 * 基于MySQL持久化的对话记忆
 * @Author: GuihaoLv
 */
@Slf4j
@Lazy
public class MysqlBaseChatMemory implements ChatMemory {

    private final ChatMessageMapper chatMessageMapper;
    private final ObjectMapper objectMapper;

    public MysqlBaseChatMemory(ChatMessageMapper chatMessageMapper) {
        this.chatMessageMapper = chatMessageMapper;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        // 获取当前会话的最大消息序号
        Integer maxOrder = chatMessageMapper.getMaxMessageOrder(conversationId);
        int startOrder = maxOrder == null ? 0 : maxOrder + 1;

        // 将Spring AI的Message对象转换为数据库实体
        List<ChatMessage> chatMessages = new ArrayList<>();
        for (int i = 0; i < messages.size(); i++) {
            Message message = messages.get(i);
            ChatMessage chatMessage = new ChatMessage();
            chatMessage.setConversationId(conversationId);
            chatMessage.setMessageType(String.valueOf(message.getMessageType()));
            chatMessage.setMessageContent(serializeMessage(message));
            chatMessage.setMessageOrder(startOrder + i);
            chatMessages.add(chatMessage);
        }

        // 批量插入数据库
        if (!chatMessages.isEmpty()) {
            chatMessageMapper.batchInsert(chatMessages);
            log.info("保存了 {} 条消息到数据库，会话ID: {}", chatMessages.size(), conversationId);
        }
    }

    @Override
    public List<Message> get(String conversationId) {
        // 从数据库查询消息
        List<ChatMessage> chatMessages = chatMessageMapper.findByConversationId(conversationId);

        // 将数据库实体转换为Spring AI的Message对象
        List<Message> messages = new ArrayList<>();
        for (ChatMessage chatMessage : chatMessages) {
            try {
                Message message = deserializeMessage(chatMessage.getMessageContent(), chatMessage.getMessageType());
                messages.add(message);
            } catch (Exception e) {
                log.error("反序列化消息失败，会话ID: {}, 消息序号: {}",
                        conversationId, chatMessage.getMessageOrder(), e);
            }
        }

        log.info("从数据库加载了 {} 条消息，会话ID: {}", messages.size(), conversationId);
        return messages;
    }

    @Override
    public void clear(String conversationId) {
        int deletedCount = chatMessageMapper.deleteByConversationId(conversationId);
        log.info("清空了 {} 条消息，会话ID: {}", deletedCount, conversationId);
    }

    /**
     * 序列化消息为JSON字符串
     */
    private String serializeMessage(Message message) {
        try {
            return objectMapper.writeValueAsString(message);
        } catch (JsonProcessingException e) {
            log.error("序列化消息失败", e);
            throw new RuntimeException("序列化消息失败", e);
        }
    }

    /**
     * 从JSON字符串反序列化消息
     */
    private Message deserializeMessage(String json, String messageType) {
        try {
            // 根据消息类型反序列化成对应的Message实现类
            String typeUpper = messageType.toUpperCase();
            return switch (typeUpper) {
                case "USER" -> objectMapper.readValue(json, UserMessage.class);
                case "ASSISTANT" -> objectMapper.readValue(json, AssistantMessage.class);
                case "SYSTEM" -> objectMapper.readValue(json, SystemMessage.class);
                default -> throw new IllegalArgumentException("未知的消息类型: " + messageType);
            };
        } catch (Exception e) {
            log.error("反序列化消息失败，JSON: {}, 类型: {}", json, messageType, e);
            throw new RuntimeException("反序列化消息失败", e);
        }
    }
}
