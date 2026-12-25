package com.study.wsm.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * 人员负载视图。
 * 负载率 = (该周已登记工时 + 该周到期未完成工作项的剩余预估工时) / 周可用工时。
 * level 取值：超载(&gt;=100%) / 饱和(&gt;=80%) / 正常(&gt;0) / 空闲(=0)。
 */
public record WorkloadResponse(
        LocalDate weekStart,
        int weeks,
        List<WeekInfo> weekInfos,
        List<Row> rows) {

    public record WeekInfo(String label, LocalDate start, LocalDate end, boolean current) {
    }

    public record Row(
            String memberName,
            String role,
            double capacityHours,
            double totalLoggedHours,
            double totalPlannedHours,
            int avgLoadPercent,
            String level,
            List<Cell> cells) {
    }

    public record Cell(String weekLabel, double loggedHours, double plannedHours, int loadPercent, String level) {
    }

    /** 概览页「负载 TOP」使用的精简项 */
    public record LoadItem(String memberName, int loadPercent, double hours, String level) {
    }
}
