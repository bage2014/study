package com.study.wsm.dto;

import java.util.List;

/**
 * 全局概览统计：项目数量与分布、总工时、整体进度、风险项目、负载 TOP、近几周工时趋势。
 */
public record OverviewStatResponse(
        int projectCount,
        List<NameCount> byStatus,
        List<NameCount> byStage,
        List<NameCount> byType,
        double totalEstimateHours,
        double totalLoggedHours,
        int overallProgressPercent,
        int overdueProjectCount,
        int riskyProjectCount,
        List<WeeklyHours> weeklyHours,
        List<WorkloadResponse.LoadItem> topLoads,
        List<ProjectSummaryItem> attentionProjects) {
}
