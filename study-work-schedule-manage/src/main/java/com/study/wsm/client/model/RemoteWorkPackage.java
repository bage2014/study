package com.study.wsm.client.model;

import java.time.LocalDate;

/** 远端工作项（OpenProject Work Package）在本薄层中的标准形态 */
public record RemoteWorkPackage(
        String externalId,
        String projectCode,
        String subject,
        String assignee,
        String status,
        String type,
        Double estimatedHours,
        LocalDate startDate,
        LocalDate dueDate) {
}
