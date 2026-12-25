package com.example.agent.tool.builtin;

import com.example.agent.tool.AbstractAgentTool;
import com.example.agent.tool.ToolAuditor;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

/**
 * 只读工具示例：时间。用于把"今天/明天"等相对时间变成绝对时间。
 */
@Component
public class TimeTool extends AbstractAgentTool {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss XXX EEEE");

    public TimeTool(ToolAuditor auditor) {
        super(auditor);
    }

    @Override
    public String name() {
        return "getCurrentTime";
    }

    @Override
    public String description() {
        return "获取当前时间（含时区与星期），用于换算相对日期";
    }

    @Tool(description = "获取服务器当前时间，返回 yyyy-MM-dd HH:mm:ss 格式并带时区与星期")
    public String getCurrentTime() {
        return auditor().execute(name(), ToolAuditor.args(),
                () -> ZonedDateTime.now().format(FORMATTER));
    }
}
