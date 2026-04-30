package com.zl.agent.chatMemory;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * 会话消息实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 会话ID
     */
    private String conversationId;

    /**
     * 消息类型（USER/ASSISTANT/SYSTEM）
     */
    private String messageType;

    /**
     * 消息内容
     */
    private String messageContent;

    /**
     * 消息顺序
     */
    private Integer messageOrder;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
