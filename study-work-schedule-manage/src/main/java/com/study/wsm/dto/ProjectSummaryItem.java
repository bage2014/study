package com.study.wsm.dto;

import java.time.LocalDate;

/**
 * 项目汇总行：列表页与概览页共用的标准视图。
 * estimateHours 为预估工时（台账维护值优先，缺失时取工作项预估合计）；
 * riskLevel 取值 高 / 中 / 正常。
 */
public record ProjectSummaryItem(
        String code,
        String name,
        String projectType,
        String owner,
        String stage,
        String status,
        LocalDate planStart,
        LocalDate planEnd,
        double estimateHours,
        double loggedHours,
        int totalTasks,
        int closedTasks,
        int inProgressTasks,
        int openTasks,
        int overdueTasks,
        int progressPercent,
        int hoursProgressPercent,
        String riskLevel,
        String riskReason,
        String members) {
}
