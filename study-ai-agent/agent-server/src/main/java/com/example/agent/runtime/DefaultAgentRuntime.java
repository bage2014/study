package com.example.agent.runtime;

import com.example.agent.config.AgentProperties;
import com.example.agent.context.AssembledContext;
import com.example.agent.context.ContextAssembler;
import com.example.agent.llm.LlmGateway;
import com.example.agent.llm.LlmRequest;
import com.example.agent.memory.ConversationMemory;
import com.example.agent.support.TokenEstimator;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 默认运行时：负责状态机、三重护栏、轨迹落库、记忆写入；
 * 模型调用与工具循环委托给 {@link LlmGateway}。
 */
@Service
public class DefaultAgentRuntime implements AgentRuntime {

    private static final Logger log = LoggerFactory.getLogger(DefaultAgentRuntime.class);

    private final LlmGateway llmGateway;
    private final ContextAssembler contextAssembler;
    private final ConversationMemory memory;
    private final AgentRunRepository repository;
    private final AgentProperties properties;

    public DefaultAgentRuntime(LlmGateway llmGateway,
                               ContextAssembler contextAssembler,
                               ConversationMemory memory,
                               AgentRunRepository repository,
                               AgentProperties properties) {
        this.llmGateway = llmGateway;
        this.contextAssembler = contextAssembler;
        this.memory = memory;
        this.repository = repository;
        this.properties = properties;
    }

    @Override
    public AgentResult run(AgentCommand command) {
        String runId = UUID.randomUUID().toString();
        Instant startedAt = Instant.now();
        insertRunningRun(runId, command, startedAt);
        BudgetGuard guard = BudgetGuard.of(startedAt, properties);

        try (RunContext.Scope ignored = RunContext.open(runId)) {
            guard.checkDuration();
            AssembledContext context = contextAssembler.assemble(command);
            guard.checkInputTokens(context.estimatedTokens());
            recordStep(runId, "context", "assemble", "SUCCESS", context.summary(), 0);

            long modelStart = System.nanoTime();
            String answer = llmGateway.complete(new LlmRequest(context.systemPrompt(), context.userPrompt()));
            recordStep(runId, "model", properties.getLlm().getModel(), "SUCCESS",
                    "answerChars=" + answer.length(), elapsedMs(modelStart));

            guard.checkDuration();
            return complete(runId, command, context, answer, TokenEstimator.estimate(answer), startedAt,
                    RunState.DONE, "COMPLETED");
        } catch (BudgetExceededException e) {
            log.warn("run {} 触发护栏: {}", runId, e.getMessage());
            finishFailed(runId, RunState.ABORTED, "BUDGET_EXCEEDED", e.getMessage());
            recordStep(runId, "runtime", "budget", "ABORTED", e.getMessage(), 0);
            throw e;
        } catch (RuntimeException e) {
            log.error("run {} 执行失败", runId, e);
            finishFailed(runId, RunState.FAILED, "MODEL_ERROR", e.getMessage());
            recordStep(runId, "runtime", "error", "FAILED", e.getMessage(), 0);
            if (e instanceof AgentException agentException) {
                throw agentException;
            }
            throw new AgentException("MODEL_ERROR", "模型调用失败：" + e.getMessage(), e);
        }
    }

    @Override
    public Flux<AgentStreamEvent> stream(AgentCommand command) {
        return Flux.defer(() -> {
            String runId = UUID.randomUUID().toString();
            Instant startedAt = Instant.now();
            insertRunningRun(runId, command, startedAt);
            BudgetGuard guard = BudgetGuard.of(startedAt, properties);
            RunContext.Scope scope = RunContext.open(runId);

            AssembledContext context;
            try {
                guard.checkDuration();
                context = contextAssembler.assemble(command);
                guard.checkInputTokens(context.estimatedTokens());
                recordStep(runId, "context", "assemble", "SUCCESS", context.summary(), 0);
            } catch (RuntimeException e) {
                scope.close();
                finishFailed(runId, RunState.ABORTED, codeOf(e), e.getMessage());
                return Flux.just(new AgentStreamEvent.Failed(runId, codeOf(e), e.getMessage()));
            }

            StringBuilder buffer = new StringBuilder();
            long modelStart = System.nanoTime();
            Flux<AgentStreamEvent> body = Flux.concat(
                    Mono.just((AgentStreamEvent) new AgentStreamEvent.Started(runId)),
                    llmGateway.stream(new LlmRequest(context.systemPrompt(), context.userPrompt()))
                            .map(chunk -> {
                                buffer.append(chunk);
                                return (AgentStreamEvent) new AgentStreamEvent.Delta(chunk);
                            }),
                    Mono.fromCallable(() -> (AgentStreamEvent) new AgentStreamEvent.Completed(
                            complete(runId, command, context, buffer.toString(),
                                    TokenEstimator.estimate(buffer.toString()), startedAt,
                                    RunState.DONE, "COMPLETED"))));

            return body.onErrorResume(error -> {
                log.error("run {} 流式执行失败", runId, error);
                recordStep(runId, "model", properties.getLlm().getModel(), "FAILED",
                        error.getMessage(), elapsedMs(modelStart));
                finishFailed(runId, RunState.FAILED, codeOf(error), error.getMessage());
                return Mono.just(new AgentStreamEvent.Failed(runId, codeOf(error), error.getMessage()));
            }).doFinally(signal -> scope.close());
        });
    }

    @Override
    public AgentResult find(String runId) {
        AgentRunRecord record = repository.findRun(runId)
                .orElseThrow(() -> new AgentException("RUN_NOT_FOUND", "未找到运行记录：" + runId));
        long duration = record.finishedAt() == null
                ? Duration.between(record.startedAt(), Instant.now()).toMillis()
                : Duration.between(record.startedAt(), record.finishedAt()).toMillis();
        return new AgentResult(record.runId(), record.conversationId(), record.status(), record.stopReason(),
                record.answer(), record.inputTokens(), record.outputTokens(), duration,
                repository.findSteps(runId));
    }

    private void insertRunningRun(String runId, AgentCommand command, Instant startedAt) {
        repository.insertRun(new AgentRunRecord(runId, command.conversationId(), command.tenantId(),
                command.userId(), command.message(), null, RunState.RUNNING.name(), null,
                properties.getPrompt().getVersion(), properties.getLlm().getModel(), 0, 0, startedAt, null));
    }

    private AgentResult complete(String runId, AgentCommand command, AssembledContext context, String answer,
                                 int outputTokens, Instant startedAt, RunState state, String stopReason) {
        Instant finishedAt = Instant.now();
        repository.finishRun(runId, state.name(), stopReason, answer,
                context.estimatedTokens(), outputTokens, finishedAt);
        memory.append(command.conversationId(), "user", command.message());
        memory.append(command.conversationId(), "assistant", answer);
        List<AgentStepRecord> steps = repository.findSteps(runId);
        return new AgentResult(runId, command.conversationId(), state.name(), stopReason, answer,
                context.estimatedTokens(), outputTokens,
                Duration.between(startedAt, finishedAt).toMillis(), steps);
    }

    private void finishFailed(String runId, RunState state, String stopReason, String message) {
        repository.finishRun(runId, state.name(), stopReason, "运行未完成：" + message, 0, 0, Instant.now());
    }

    private void recordStep(String runId, String type, String name, String status, String detail, long durationMs) {
        repository.insertStep(new AgentStepRecord(UUID.randomUUID().toString(), runId,
                repository.nextSeq(runId), type, name, status, detail, durationMs, Instant.now()));
    }

    private String codeOf(Throwable error) {
        if (error instanceof AgentException agentException) {
            return agentException.getCode();
        }
        return "MODEL_ERROR";
    }

    private long elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }
}
