package com.example.agent.memory;

import java.util.List;

/**
 * 短期记忆：会话内最近若干轮对话。长期记忆（向量库）与滚动摘要在此接口下扩展。
 */
public interface ConversationMemory {

    void append(String conversationId, String role, String content);

    List<MemoryMessage> recent(String conversationId, int limit);
}
