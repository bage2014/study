package com.study.wsm.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * 单项目概览：基础汇总 + 工作项状态分布 + 近 4 周工时趋势 + 工作项清单 + 成员工时。
 */
public record OverviewResponse(
        ProjectSummaryItem project,
        List<NameCount> statusDistribution,
        List<NameCount> typeDistribution,
        List<WeeklyHours> weeklyHours,
        List<WorkPackageView> workPackages,
        List<MemberCost> members) {

    /** 工作项视图：附带已登记工时与剩余工时 */
    public record WorkPackageView(
            String externalId,
            String subject,
            String assignee,
            String status,
            String type,
            double estimatedHours,
            double loggedHours,
            double remainingHours,
            LocalDate dueDate,
            boolean overdue) {
    }

    /** 成员工时视图 */
    public record MemberCost(String name, double loggedHours, double remainingHours, int openTasks) {
    }
}
