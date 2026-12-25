package com.example.cidi.release.project;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

/**
 * 单个项目的运行态：哪个槽接流量、两个槽的镜像 tag、当前灰度比例。
 */
@Entity
@Table(name = "release_env", uniqueConstraints = @UniqueConstraint(columnNames = "projectId"))
public class ReleaseEnv {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long projectId;

    @Column(nullable = false, length = 16)
    private String activeSlot = "blue";

    @Column(length = 128)
    private String tagBlue;

    @Column(length = 128)
    private String tagGreen;

    @Column(nullable = false)
    private Integer canaryPct = 0;

    @Column(nullable = false)
    private Instant updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getActiveSlot() {
        return activeSlot;
    }

    public void setActiveSlot(String activeSlot) {
        this.activeSlot = activeSlot;
    }

    public String getTagBlue() {
        return tagBlue;
    }

    public void setTagBlue(String tagBlue) {
        this.tagBlue = tagBlue;
    }

    public String getTagGreen() {
        return tagGreen;
    }

    public void setTagGreen(String tagGreen) {
        this.tagGreen = tagGreen;
    }

    public Integer getCanaryPct() {
        return canaryPct;
    }

    public void setCanaryPct(Integer canaryPct) {
        this.canaryPct = canaryPct;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
