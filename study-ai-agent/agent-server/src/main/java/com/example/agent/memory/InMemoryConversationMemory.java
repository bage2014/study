package com.example.agent.memory;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * 进程内短期记忆（v0.1）：单实例可用，重启即丢。
 * 多实例部署时替换为 Redis / 数据库实现，接口不变。
 */
@Component
public class InMemoryConversationMemory implements ConversationMemory {

    private static final int MAX_MESSAGES_PER_CONVERSATION = 200;

    private final Map<String, Deque<MemoryMessage>> store = new ConcurrentHashMap<>();

    @Override
    public void append(String conversationId, String role, String content) {
        Deque<MemoryMessage> messages = store.computeIfAbsent(conversationId, key -> new ArrayDeque<>());
        synchronized (messages) {
            messages.addLast(new MemoryMessage(role, content, Instant.now()));
            while (messages.size() > MAX_MESSAGES_PER_CONVERSATION) {
                messages.removeFirst();
            }
        }
    }

    @Override
    public List<MemoryMessage> recent(String conversationId, int limit) {
        Deque<MemoryMessage> messages = store.get(conversationId);
        if (messages == null) {
            return List.of();
        }
        synchronized (messages) {
            int size = messages.size();
            int skip = Math.max(0, size - limit);
            List<MemoryMessage> result = new ArrayList<>(Math.min(size, limit));
            int index = 0;
            for (MemoryMessage message : messages) {
                if (index++ >= skip) {
                    result.add(message);
                }
            }
            return result;
        }
    }
}
