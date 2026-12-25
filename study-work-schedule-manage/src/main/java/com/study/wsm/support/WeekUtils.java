package com.study.wsm.support;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/** 周维度计算工具：周一为每周起点 */
public final class WeekUtils {

    private WeekUtils() {
    }

    public static LocalDate mondayOf(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    public static LocalDate sundayOf(LocalDate weekStart) {
        return weekStart.plusDays(6);
    }

    public static String label(LocalDate weekStart) {
        LocalDate end = sundayOf(weekStart);
        return String.format("%02d-%02d ~ %02d-%02d", weekStart.getMonthValue(), weekStart.getDayOfMonth(),
                end.getMonthValue(), end.getDayOfMonth());
    }

    /** 目标日期落在窗口内的第几周（0 基），超出窗口返回 -1 */
    public static int weekIndexOf(LocalDate target, LocalDate windowStart, int weeks) {
        if (target == null || target.isBefore(windowStart)) {
            return -1;
        }
        long days = java.time.temporal.ChronoUnit.DAYS.between(windowStart, mondayOf(target));
        int index = (int) (days / 7);
        return index >= 0 && index < weeks ? index : -1;
    }
}
