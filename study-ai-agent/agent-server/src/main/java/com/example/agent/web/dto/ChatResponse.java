package com.example.agent.web.dto;

import com.example.agent.runtime.AgentResult;
import java.util.List;

/**
 * Agent 调用结果。
 *
 * @param runId        本次运行 id，可用于查询轨迹
 * @param status       终态：DONE / FAILED / ABORTED
 * @param stopReason   终止原因：COMPLETED / BUDGET_EXCEEDED / MODEL_ERROR
 * @param answer       模型最终回答（失败时为未完成说明）
 * @param usage        token 估算用量
 * @param durationMs   端到端耗时
 * @param steps        轨迹：上下文装配、模型调用、工具调用
 */
public record ChatResponse(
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

    public static ChatResponse from(AgentResult result) {
        List<Step> steps = result.steps().stream()
                .map(step -> new Step(step.seq(), step.stepType(), step.name(), step.status(),
                        step.detail(), step.durationMs()))
                .toList();
        return new ChatResponse(result.runId(), result.conversationId(), result.status(), result.stopReason(),
                result.answer(), new Usage(result.inputTokens(), result.outputTokens()),
                result.durationMs(), steps);
    }
}
