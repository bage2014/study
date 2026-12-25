package com.example.agent.config;

import java.math.BigDecimal;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Agent 全部可调参数集中管理：便于后续迁移到 Nacos / 支持动态刷新。
 * 只承载"业务策略"，模型协议相关配置仍使用 spring.ai.* 官方键。
 */
@ConfigurationProperties(prefix = "agent")
public class AgentProperties {

    private final Llm llm = new Llm();
    private final Loop loop = new Loop();
    private final Budget budget = new Budget();
    private final Context context = new Context();
    private final Memory memory = new Memory();
    private final Tool tool = new Tool();
    private final Prompt prompt = new Prompt();
    private final Stream stream = new Stream();

    public Llm getLlm() {
        return llm;
    }

    public Loop getLoop() {
        return loop;
    }

    public Budget getBudget() {
        return budget;
    }

    public Context getContext() {
        return context;
    }

    public Memory getMemory() {
        return memory;
    }

    public Tool getTool() {
        return tool;
    }

    public Prompt getPrompt() {
        return prompt;
    }

    public Stream getStream() {
        return stream;
    }

    public enum LlmMode {
        /** 离线演示网关：不调用真实模型，用于本地跑通链路 */
        ECHO,
        /** 通过 Spring AI ChatClient 调用真实模型 */
        SPRING_AI
    }

    public static class Llm {
        private LlmMode mode = LlmMode.ECHO;
        /** 仅用于台账记录，实际生效的模型由 spring.ai.* 决定 */
        private String model = "deepseek-chat";
        private double temperature = 0.2;

        public LlmMode getMode() {
            return mode;
        }

        public void setMode(LlmMode mode) {
            this.mode = mode;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public double getTemperature() {
            return temperature;
        }

        public void setTemperature(double temperature) {
            this.temperature = temperature;
        }
    }

    public static class Loop {
        private int maxRounds = 8;
        private Duration maxDuration = Duration.ofSeconds(120);

        public int getMaxRounds() {
            return maxRounds;
        }

        public void setMaxRounds(int maxRounds) {
            this.maxRounds = maxRounds;
        }

        public Duration getMaxDuration() {
            return maxDuration;
        }

        public void setMaxDuration(Duration maxDuration) {
            this.maxDuration = maxDuration;
        }
    }

    public static class Budget {
        private int maxInputTokens = 32000;
        private int maxOutputTokens = 8000;
        private BigDecimal maxCost = new BigDecimal("0.50");

        public int getMaxInputTokens() {
            return maxInputTokens;
        }

        public void setMaxInputTokens(int maxInputTokens) {
            this.maxInputTokens = maxInputTokens;
        }

        public int getMaxOutputTokens() {
            return maxOutputTokens;
        }

        public void setMaxOutputTokens(int maxOutputTokens) {
            this.maxOutputTokens = maxOutputTokens;
        }

        public BigDecimal getMaxCost() {
            return maxCost;
        }

        public void setMaxCost(BigDecimal maxCost) {
            this.maxCost = maxCost;
        }
    }

    public static class Context {
        private double instructionRatio = 0.10;
        private double retrievalRatio = 0.30;
        private double historyRatio = 0.40;
        private double reservedRatio = 0.20;

        public double getInstructionRatio() {
            return instructionRatio;
        }

        public void setInstructionRatio(double instructionRatio) {
            this.instructionRatio = instructionRatio;
        }

        public double getRetrievalRatio() {
            return retrievalRatio;
        }

        public void setRetrievalRatio(double retrievalRatio) {
            this.retrievalRatio = retrievalRatio;
        }

        public double getHistoryRatio() {
            return historyRatio;
        }

        public void setHistoryRatio(double historyRatio) {
            this.historyRatio = historyRatio;
        }

        public double getReservedRatio() {
            return reservedRatio;
        }

        public void setReservedRatio(double reservedRatio) {
            this.reservedRatio = reservedRatio;
        }
    }

    public static class Memory {
        private int maxMessages = 50;

        public int getMaxMessages() {
            return maxMessages;
        }

        public void setMaxMessages(int maxMessages) {
            this.maxMessages = maxMessages;
        }
    }

    public static class Tool {
        private int maxExposed = 20;
        private Duration executionTimeout = Duration.ofSeconds(15);

        public int getMaxExposed() {
            return maxExposed;
        }

        public void setMaxExposed(int maxExposed) {
            this.maxExposed = maxExposed;
        }

        public Duration getExecutionTimeout() {
            return executionTimeout;
        }

        public void setExecutionTimeout(Duration executionTimeout) {
            this.executionTimeout = executionTimeout;
        }
    }

    public static class Prompt {
        private String systemLocation = "classpath:prompts/system.md";
        private String version = "v1";

        public String getSystemLocation() {
            return systemLocation;
        }

        public void setSystemLocation(String systemLocation) {
            this.systemLocation = systemLocation;
        }

        public String getVersion() {
            return version;
        }

        public void setVersion(String version) {
            this.version = version;
        }
    }

    public static class Stream {
        private Duration timeout = Duration.ofSeconds(300);

        public Duration getTimeout() {
            return timeout;
        }

        public void setTimeout(Duration timeout) {
            this.timeout = timeout;
        }
    }
}
