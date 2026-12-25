package com.study.wsm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * 工时记录（对应 OpenProject 的 Time Entry），人员负载与项目进度都基于它计算。
 */
@Entity
@Table(name = "wsm_time_entry", indexes = {
        @Index(name = "idx_te_project", columnList = "projectCode"),
        @Index(name = "idx_te_member_date", columnList = "memberName,workDate")
})
public class TimeEntryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String externalId;

    @Column(nullable = false, length = 64)
    private String projectCode;

    @Column(length = 64)
    private String workPackageExternalId;

    @Column(nullable = false, length = 64)
    private String memberName;

    @Column(nullable = false)
    private LocalDate workDate;

    @Column(nullable = false)
    private Double hours;

    /** 活动类型：开发 / 测试 / 设计 / 评审 ... */
    @Column(length = 32)
    private String activity;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public String getProjectCode() {
        return projectCode;
    }

    public void setProjectCode(String projectCode) {
        this.projectCode = projectCode;
    }

    public String getWorkPackageExternalId() {
        return workPackageExternalId;
    }

    public void setWorkPackageExternalId(String workPackageExternalId) {
        this.workPackageExternalId = workPackageExternalId;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public LocalDate getWorkDate() {
        return workDate;
    }

    public void setWorkDate(LocalDate workDate) {
        this.workDate = workDate;
    }

    public Double getHours() {
        return hours;
    }

    public void setHours(Double hours) {
        this.hours = hours;
    }

    public String getActivity() {
        return activity;
    }

    public void setActivity(String activity) {
        this.activity = activity;
    }
}
