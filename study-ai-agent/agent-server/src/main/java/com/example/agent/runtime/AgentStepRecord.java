package com.example.agent.runtime;

import java.time.Instant;

/**
 * agent_step 表行对象：轨迹的最小单元（上下文装配 / 模型调用 / 工具调用）。
 */
public record AgentStepRecord(
        String stepId,
        String runId,
        int seq,
        String stepType,
        String name,
        String status,
        String detail,
        long durationMs,
        Instant createdAt) {
}
