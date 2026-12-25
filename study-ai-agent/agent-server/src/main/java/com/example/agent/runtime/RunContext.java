package com.example.agent.runtime;

/**
 * 运行上下文传递：工具执行时需要知道"当前是哪次 run"才能写轨迹。
 * 注意：这里用的是 ThreadLocal，异步/虚拟线程下必须显式传递，详见技术方案 §6.1。
 */
public final class RunContext {

    private static final ThreadLocal<String> CURRENT_RUN = new ThreadLocal<>();

    private RunContext() {
    }

    public static Scope open(String runId) {
        String previous = CURRENT_RUN.get();
        CURRENT_RUN.set(runId);
        return () -> {
            if (previous == null) {
                CURRENT_RUN.remove();
            } else {
                CURRENT_RUN.set(previous);
            }
        };
    }

    public static String currentRunId() {
        return CURRENT_RUN.get();
    }

    @FunctionalInterface
    public interface Scope extends AutoCloseable {
        @Override
        void close();
    }
}
