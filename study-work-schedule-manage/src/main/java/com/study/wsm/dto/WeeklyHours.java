package com.study.wsm.dto;

import java.time.LocalDate;

/** 周工时聚合项，用于趋势条形图 */
public record WeeklyHours(String label, LocalDate weekStart, double hours) {
}
