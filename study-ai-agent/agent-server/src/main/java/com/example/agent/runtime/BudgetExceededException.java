package com.example.agent.runtime;

/**
 * 预算/护栏被触发：属于"可预期的终止"，调用方应据此给出"部分结果 + 终止原因"。
 */
public class BudgetExceededException extends AgentException {

    public BudgetExceededException(String message) {
        super("BUDGET_EXCEEDED", message);
    }
}
