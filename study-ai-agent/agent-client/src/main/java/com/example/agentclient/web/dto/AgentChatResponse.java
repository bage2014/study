package com.example.agentclient.web.dto;

import java.util.List;

/**
 * Agent 返回结果（与 agent-server 的 ChatResponse 结构一致）。
 */
public record AgentChatResponse(
        String runId,
        String conversationId,
        String status,
        String stopReason,
        String answer,
        Usage usage,
        long durationMs,
        List<Step> steps) {

    public record Usage(int inputTokens, int outputTokens) {
    }

    public record Step(int seq, String type, String name, String status, String detail, long durationMs) {
    }
}
