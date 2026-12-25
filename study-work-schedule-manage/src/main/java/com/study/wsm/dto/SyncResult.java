package com.study.wsm.dto;

import java.time.LocalDateTime;

/** 同步结果 */
public record SyncResult(
        String mode,
        int projectCount,
        int workPackageCount,
        int timeEntryCount,
        int memberCount,
        LocalDateTime syncedAt) {
}
