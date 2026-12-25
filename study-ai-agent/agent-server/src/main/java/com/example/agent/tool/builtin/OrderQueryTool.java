package com.example.agent.tool.builtin;

import com.example.agent.tool.AbstractAgentTool;
import com.example.agent.tool.ToolAuditor;
import java.util.Map;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * 只读工具示例：订单查询。真实项目里替换为调用订单服务（注意加鉴权与超时）。
 */
@Component
public class OrderQueryTool extends AbstractAgentTool {

    private static final Map<String, String> ORDERS = Map.of(
            "ORD-1001", "已发货，承运商：顺丰，运单号：SF1234567890，预计 2 日内送达",
            "ORD-1002", "待支付，下单时间 2026-12-20 10:12，超时未支付将自动取消",
            "ORD-1003", "已签收，签收时间 2026-12-18 16:40");

    public OrderQueryTool(ToolAuditor auditor) {
        super(auditor);
    }

    @Override
    public String name() {
        return "queryOrderStatus";
    }

    @Override
    public String description() {
        return "按订单号查询订单当前状态与物流信息";
    }

    @Tool(description = "按订单号查询订单状态；仅当用户提供了明确订单号时调用，不要猜测订单号")
    public String queryOrderStatus(@ToolParam(description = "订单号，形如 ORD-1001") String orderId) {
        return auditor().execute(name(), ToolAuditor.args("orderId", orderId), () -> {
            String status = ORDERS.get(orderId);
            return status == null ? "未找到订单 " + orderId + "，请向用户确认订单号是否正确" : status;
        });
    }
}
