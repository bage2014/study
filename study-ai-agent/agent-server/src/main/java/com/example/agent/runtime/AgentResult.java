package com.example.agent.runtime;

import java.util.List;

/**
 * 一次 run 的最终结果（同步接口与流式接口共用）。
 */
public record AgentResult(
        String runId,
        String conversationId,
        String status,
        String stopReason,
        String answer,
        int inputTokens,
        int outputTokens,
        long durationMs,
        List<AgentStepRecord> steps) {
}
