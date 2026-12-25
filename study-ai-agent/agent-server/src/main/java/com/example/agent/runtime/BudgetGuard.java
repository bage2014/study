package com.example.agent.runtime;

import com.example.agent.config.AgentProperties;
import java.time.Duration;
import java.time.Instant;

/**
 * 三重护栏：墙钟时长、输入 token、输出 token。
 * 任一触发即抛 {@link BudgetExceededException}，由运行时记录 stopReason 后返回部分结果。
 */
public class BudgetGuard {

    private final Instant startedAt;
    private final Duration maxDuration;
    private final int maxInputTokens;
    private final int maxOutputTokens;

    private BudgetGuard(Instant startedAt, Duration maxDuration, int maxInputTokens, int maxOutputTokens) {
        this.startedAt = startedAt;
        this.maxDuration = maxDuration;
        this.maxInputTokens = maxInputTokens;
        this.maxOutputTokens = maxOutputTokens;
    }

    public static BudgetGuard of(Instant startedAt, AgentProperties properties) {
        return new BudgetGuard(startedAt,
                properties.getLoop().getMaxDuration(),
                properties.getBudget().getMaxInputTokens(),
                properties.getBudget().getMaxOutputTokens());
    }

    public void checkDuration() {
        Duration elapsed = Duration.between(startedAt, Instant.now());
        if (elapsed.compareTo(maxDuration) > 0) {
            throw new BudgetExceededException("单次运行超过最大时长 " + maxDuration.toSeconds() + "s");
        }
    }

    public void checkInputTokens(int tokens) {
        if (tokens > maxInputTokens) {
            throw new BudgetExceededException(
                    "输入 token 估算 " + tokens + " 超过上限 " + maxInputTokens + "，请压缩上下文");
        }
    }

    public void checkOutputTokens(int tokens) {
        if (tokens > maxOutputTokens) {
            throw new BudgetExceededException(
                    "输出 token 估算 " + tokens + " 超过上限 " + maxOutputTokens);
        }
    }
}
