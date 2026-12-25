package com.example.agent.runtime;

/**
 * run 状态机：跨请求状态必须落库，不能只放在内存或 ThreadLocal 里。
 */
public enum RunState {
    CREATED,
    RUNNING,
    WAITING_USER,
    DONE,
    FAILED,
    ABORTED
}
