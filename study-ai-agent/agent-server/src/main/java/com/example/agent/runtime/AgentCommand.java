package com.example.agent.runtime;

/**
 * 一次 Agent 调用的入参。
 *
 * @param conversationId 会话 id，用于装配短期记忆
 * @param message        用户本轮输入
 * @param tenantId       租户 id，用于隔离与配额（可为空）
 * @param userId         用户 id，用于审计（可为空）
 */
public record AgentCommand(String conversationId, String message, String tenantId, String userId) {
}
