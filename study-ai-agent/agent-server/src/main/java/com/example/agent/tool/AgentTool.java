package com.example.agent.tool;

/**
 * 业务工具统一契约：既是 Spring AI 的 @Tool 载体，也能被调用方单独列举。
 */
public interface AgentTool {

    String name();

    String description();
}
