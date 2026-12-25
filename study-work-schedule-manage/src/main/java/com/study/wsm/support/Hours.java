package com.study.wsm.support;

import com.study.wsm.dto.WeeklyHours;
import com.study.wsm.entity.TimeEntryEntity;
import com.study.wsm.entity.WorkPackageEntity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 工时相关计算工具：按工作项聚合、剩余工时、周趋势、数值取整 */
public final class Hours {

    private Hours() {
    }

    public static double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    public static int percent(double numerator, double denominator) {
        if (denominator <= 0) {
            return 0;
        }
        return (int) Math.round(numerator * 100.0 / denominator);
    }

    /** 按工作项汇总已登记工时 */
    public static Map<String, Double> loggedByWorkPackage(Collection<TimeEntryEntity> entries) {
        Map<String, Double> result = new HashMap<>();
        for (TimeEntryEntity entry : entries) {
            if (entry.getWorkPackageExternalId() == null) {
                continue;
            }
            result.merge(entry.getWorkPackageExternalId(), entry.getHours() == null ? 0D : entry.getHours(), Double::sum);
        }
        return result;
    }

    /** 剩余工时 = max(预估 - 已登记, 0)；已完成工作项剩余为 0 */
    public static double remainingHours(WorkPackageEntity workPackage, Map<String, Double> loggedByWorkPackage) {
        if ("CLOSED".equalsIgnoreCase(workPackage.getStatus())) {
            return 0D;
        }
        double estimated = workPackage.getEstimatedHours() == null ? 0D : workPackage.getEstimatedHours();
        double logged = loggedByWorkPackage.getOrDefault(workPackage.getExternalId(), 0D);
        return round1(Math.max(estimated - logged, 0D));
    }

    /** 按周聚合登记工时，窗口外的记录忽略 */
    public static List<WeeklyHours> weeklyTrend(Collection<TimeEntryEntity> entries, LocalDate windowStart, int weeks) {
        double[] sums = new double[Math.max(weeks, 1)];
        for (TimeEntryEntity entry : entries) {
            int index = WeekUtils.weekIndexOf(entry.getWorkDate(), windowStart, sums.length);
            if (index >= 0) {
                sums[index] += entry.getHours() == null ? 0D : entry.getHours();
            }
        }
        List<WeeklyHours> result = new ArrayList<>(sums.length);
        for (int i = 0; i < sums.length; i++) {
            LocalDate weekStart = windowStart.plusWeeks(i);
            result.add(new WeeklyHours(WeekUtils.label(weekStart), weekStart, round1(sums[i])));
        }
        return result;
    }
}
