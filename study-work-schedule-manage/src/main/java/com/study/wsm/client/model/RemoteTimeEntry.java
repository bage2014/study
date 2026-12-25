package com.study.wsm.client.model;

import java.time.LocalDate;

/** 远端工时记录（OpenProject Time Entry）在本薄层中的标准形态 */
public record RemoteTimeEntry(
        String externalId,
        String projectCode,
        String workPackageExternalId,
        String memberName,
        LocalDate workDate,
        Double hours,
        String activity) {
}
