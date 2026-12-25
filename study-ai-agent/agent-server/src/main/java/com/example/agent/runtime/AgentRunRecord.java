package com.example.agent.runtime;

import java.time.Instant;

/**
 * agent_run 表行对象。
 */
public record AgentRunRecord(
        String runId,
        String conversationId,
        String tenantId,
        String userId,
        String userInput,
        String answer,
        String status,
        String stopReason,
        String promptVersion,
        String model,
        int inputTokens,
        int outputTokens,
        Instant startedAt,
        Instant finishedAt) {
}
