package com.example.agentclient.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 调用方自己的入参（业务方只需关心"会话 + 这句话"）。
 */
public record ClientChatRequest(
        @NotBlank(message = "conversationId 不能为空") String conversationId,
        @NotBlank(message = "message 不能为空") @Size(max = 8000) String message,
        String tenantId,
        String userId) {
}
