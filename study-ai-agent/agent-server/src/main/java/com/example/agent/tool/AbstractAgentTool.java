package com.example.agent.tool;

/**
 * 工具基类：统一持有审计器，子类只关心业务逻辑。
 */
public abstract class AbstractAgentTool implements AgentTool {

    private final ToolAuditor auditor;

    protected AbstractAgentTool(ToolAuditor auditor) {
        this.auditor = auditor;
    }

    protected ToolAuditor auditor() {
        return auditor;
    }
}
