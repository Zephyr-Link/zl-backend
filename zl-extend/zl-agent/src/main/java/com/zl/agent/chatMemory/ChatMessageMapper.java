package com.zl.agent.chatMemory;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 会话消息Mapper接口
 * @Author: GuihaoLv
 */
@Mapper
public interface ChatMessageMapper {

    /**
     * 根据会话ID查询所有消息
     * @param conversationId 会话ID
     * @return 消息列表
     */
    List<ChatMessage> findByConversationId(@Param("conversationId") String conversationId);

    /**
     * 批量插入消息
     * @param messages 消息列表
     * @return 影响行数
     */
    int batchInsert(@Param("messages") List<ChatMessage> messages);

    /**
     * 根据会话ID删除所有消息
     * @param conversationId 会话ID
     * @return 影响行数
     */
    int deleteByConversationId(@Param("conversationId") String conversationId);

    /**
     * 查询会话中的最大消息序号
     * @param conversationId 会话ID
     * @return 最大消息序号
     */
    Integer getMaxMessageOrder(@Param("conversationId") String conversationId);
}