package com.example.agent.tool;

import java.util.List;
import org.springframework.stereotype.Component;

/**
 * 工具注册中心：统一收集 {@link AgentTool} 实现，并限制单次暴露给模型的工具数量。
 */
@Component
public class ToolCatalog {

    private final List<AgentTool> tools;

    public ToolCatalog(List<AgentTool> tools) {
        this.tools = List.copyOf(tools);
    }

    public List<ToolDescriptor> descriptors() {
        return tools.stream().map(tool -> new ToolDescriptor(tool.name(), tool.description())).toList();
    }

    public List<Object> toolObjects(int maxExposed) {
        return tools.stream().limit(Math.max(1, maxExposed)).map(tool -> (Object) tool).toList();
    }
}
