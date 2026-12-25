package com.example.agent.llm;

/**
 * 一次模型请求的最小上下文（由 ContextAssembler 产出）。
 */
public record LlmRequest(String systemPrompt, String userPrompt) {
}
