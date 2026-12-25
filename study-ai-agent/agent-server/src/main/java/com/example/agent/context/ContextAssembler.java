package com.example.agent.context;

import com.example.agent.runtime.AgentCommand;

/**
 * 上下文装配：把"指令 / 记忆 / 检索 / 当前问题"组装成一次请求的上下文。
 */
public interface ContextAssembler {

    AssembledContext assemble(AgentCommand command);
}
