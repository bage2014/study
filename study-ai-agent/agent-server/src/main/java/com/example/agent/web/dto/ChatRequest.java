package com.example.agent.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Agent 调用入参（调用方只需传这四个字段）。
 *
 * @param conversationId 会话 id，相同 id 共享短期记忆
 * @param message        用户本轮输入
 * @param tenantId       租户 id，可选，用于隔离与配额
 * @param userId         用户 id，可选，用于审计
 */
public record ChatRequest(
        @NotBlank(message = "conversationId 不能为空")
        @Size(max = 64, message = "conversationId 最长 64 字符")
        String conversationId,

        @NotBlank(message = "message 不能为空")
        @Size(max = 8000, message = "message 最长 8000 字符")
        String message,

        @Size(max = 64, message = "tenantId 最长 64 字符")
        String tenantId,

        @Size(max = 64, message = "userId 最长 64 字符")
        String userId) {
}
