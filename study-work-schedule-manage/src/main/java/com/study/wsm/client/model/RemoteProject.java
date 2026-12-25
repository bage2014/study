package com.study.wsm.client.model;

import java.time.LocalDate;

/** 远端项目（OpenProject Project）在本薄层中的标准形态 */
public record RemoteProject(
        String code,
        String name,
        String projectType,
        String owner,
        LocalDate planStart,
        LocalDate planEnd,
        String stage,
        String status,
        Double plannedHours,
        String members,
        String description) {
}
