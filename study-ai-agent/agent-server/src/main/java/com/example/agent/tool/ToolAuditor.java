package com.example.agent.tool;

import com.example.agent.config.AgentProperties;
import com.example.agent.runtime.AgentRunRepository;
import com.example.agent.runtime.AgentStepRecord;
import com.example.agent.runtime.RunContext;
import jakarta.annotation.PreDestroy;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 工具执行切面：超时、轨迹落库、异常转"模型可读错误"。
 * 业务工具只写业务逻辑，横切能力全部收在这里。
 */
@Component
public class ToolAuditor {

    private static final Logger log = LoggerFactory.getLogger(ToolAuditor.class);

    private final AgentRunRepository repository;
    private final AgentProperties properties;
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    public ToolAuditor(AgentRunRepository repository, AgentProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    public String execute(String toolName, Map<String, Object> arguments, Supplier<String> body) {
        long start = System.nanoTime();
        try {
            Future<String> future = executor.submit(body::get);
            String result = future.get(properties.getTool().getExecutionTimeout().toMillis(), TimeUnit.MILLISECONDS);
            record(toolName, arguments, "SUCCESS", shorten(result), elapsedMs(start));
            return result;
        } catch (TimeoutException e) {
            String message = "工具执行超时（>" + properties.getTool().getExecutionTimeout().toSeconds() + "s）";
            record(toolName, arguments, "TIMEOUT", message, elapsedMs(start));
            return message;
        } catch (Exception e) {
            String message = "工具执行失败：" + e.getMessage();
            record(toolName, arguments, "FAILED", message, elapsedMs(start));
            return message;
        }
    }

    private void record(String toolName, Map<String, Object> arguments, String status, String detail, long durationMs) {
        String runId = RunContext.currentRunId();
        if (runId == null) {
            log.warn("工具 {} 在无运行上下文时被调用，跳过轨迹落库", toolName);
            return;
        }
        try {
            AgentStepRecord step = new AgentStepRecord(UUID.randomUUID().toString(), runId,
                    repository.nextSeq(runId), "tool", toolName, status,
                    "args=" + arguments + ", result=" + detail, durationMs, Instant.now());
            repository.insertStep(step);
        } catch (RuntimeException e) {
            log.warn("工具轨迹落库失败: {}", e.getMessage());
        }
    }

    private long elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }

    private String shorten(String text) {
        if (text == null) {
            return "";
        }
        return text.length() <= 500 ? text : text.substring(0, 500) + "...";
    }

    @PreDestroy
    void shutdown() {
        executor.shutdownNow();
    }

    /** 便于工具实现把参数按固定顺序放进轨迹 */
    public static Map<String, Object> args(Object... keyValues) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            map.put(String.valueOf(keyValues[i]), keyValues[i + 1]);
        }
        return map;
    }
}
