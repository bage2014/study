package com.study.wsm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 项目台账（薄层本地快照）。主键业务唯一键为项目编号 code，用于 Excel 幂等导入与 OpenProject 同步。
 */
@Entity
@Table(name = "wsm_project")
public class ProjectEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Column(nullable = false, length = 200)
    private String name;

    /** 项目类型：自研产品 / 交付项目 / 技术预研 ... */
    @Column(length = 64)
    private String projectType;

    /** 负责人 */
    @Column(length = 64)
    private String owner;

    private LocalDate planStart;

    private LocalDate planEnd;

    /** 阶段：立项 / 设计 / 开发 / 测试 / 验收 / 结项 */
    @Column(length = 64)
    private String stage;

    /** 状态：进行中 / 有风险 / 已延期 / 已完成 / 已暂停 */
    @Column(length = 32)
    private String status;

    /** 台账预估总工时（Excel 导入维护；为 0 时汇总取工作项预估合计） */
    private Double plannedHours;

    /** 项目成员，逗号分隔，便于台账 Excel 直接维护 */
    @Column(length = 500)
    private String members;

    @Column(length = 500)
    private String description;

    /** 数据来源：HTTP（底座同步）/ IMPORT（Excel 台账） */
    @Column(length = 16)
    private String source;

    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getProjectType() {
        return projectType;
    }

    public void setProjectType(String projectType) {
        this.projectType = projectType;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public LocalDate getPlanStart() {
        return planStart;
    }

    public void setPlanStart(LocalDate planStart) {
        this.planStart = planStart;
    }

    public LocalDate getPlanEnd() {
        return planEnd;
    }

    public void setPlanEnd(LocalDate planEnd) {
        this.planEnd = planEnd;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getPlannedHours() {
        return plannedHours;
    }

    public void setPlannedHours(Double plannedHours) {
        this.plannedHours = plannedHours;
    }

    public String getMembers() {
        return members;
    }

    public void setMembers(String members) {
        this.members = members;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
