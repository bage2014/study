package com.example.agent.runtime;

/**
 * 流式事件：用事件类型区分"开始 / 增量 / 结束 / 失败"，调用方无需猜测数据含义。
 */
public sealed interface AgentStreamEvent {

    record Started(String runId) implements AgentStreamEvent {
    }

    record Delta(String text) implements AgentStreamEvent {
    }

    record Completed(AgentResult result) implements AgentStreamEvent {
    }

    record Failed(String runId, String code, String message) implements AgentStreamEvent {
    }
}
