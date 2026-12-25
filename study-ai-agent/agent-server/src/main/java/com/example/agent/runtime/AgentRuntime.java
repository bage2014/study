package com.example.agent.runtime;

import reactor.core.publisher.Flux;

/**
 * Agent 运行时：跨请求的状态、预算、落库、轨迹都在这一层，模型调用委托给 LlmGateway。
 */
public interface AgentRuntime {

    /** 同步执行，返回完整结果与轨迹 */
    AgentResult run(AgentCommand command);

    /** 流式执行：Started -> Delta* -> Completed / Failed */
    Flux<AgentStreamEvent> stream(AgentCommand command);

    /** 查询某次运行及其轨迹 */
    AgentResult find(String runId);
}
