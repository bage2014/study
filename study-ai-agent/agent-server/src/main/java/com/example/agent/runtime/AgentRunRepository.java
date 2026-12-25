package com.example.agent.runtime;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * 运行记录仓储：接口在 runtime 层，实现放在 persistence 包，便于后续换 MySQL / 对象存储。
 */
public interface AgentRunRepository {

    void insertRun(AgentRunRecord record);

    void finishRun(String runId, String status, String stopReason, String answer,
                   int inputTokens, int outputTokens, Instant finishedAt);

    void insertStep(AgentStepRecord step);

    /** 取该 run 的下一个轨迹序号 */
    int nextSeq(String runId);

    Optional<AgentRunRecord> findRun(String runId);

    List<AgentStepRecord> findSteps(String runId);
}
