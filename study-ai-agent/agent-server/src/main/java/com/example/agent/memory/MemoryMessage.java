package com.example.agent.memory;

import java.time.Instant;

/**
 * 一条记忆消息。
 */
public record MemoryMessage(String role, String content, Instant createdAt) {
}
