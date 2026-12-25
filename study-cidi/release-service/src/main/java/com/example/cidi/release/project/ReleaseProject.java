package com.example.cidi.release.project;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "release_project")
public class ReleaseProject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String name;

    @Column(nullable = false)
    private Long gitlabConfigId;

    private Long gitlabProjectId;

    @Column(nullable = false, length = 255)
    private String projectPath;

    @Column(nullable = false, length = 500)
    private String repoUrl;

    @Column(nullable = false, length = 128)
    private String defaultBranch = "main";

    /** 代码仓库内的构建目录，相对仓库根目录，根目录用 . */
    @Column(nullable = false, length = 255)
    private String buildDir = ".";

    @Column(nullable = false, length = 128)
    private String dockerfile = "Dockerfile";

    @Column(length = 255)
    private String registry;

    /** 镜像仓库配置 ID；为空时使用手填的 registry 地址 */
    private Long registryConfigId;

    @Column(nullable = false, length = 128)
    private String imageName;

    @Column(nullable = false, length = 64)
    private String envName = "prod";

    @Column(nullable = false)
    private Integer edgePort;

    @Column(nullable = false)
    private boolean pushImage;

    @Column(nullable = false, length = 255)
    private String smokePath = "/api/version";

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getGitlabConfigId() {
        return gitlabConfigId;
    }

    public void setGitlabConfigId(Long gitlabConfigId) {
        this.gitlabConfigId = gitlabConfigId;
    }

    public Long getGitlabProjectId() {
        return gitlabProjectId;
    }

    public void setGitlabProjectId(Long gitlabProjectId) {
        this.gitlabProjectId = gitlabProjectId;
    }

    public String getProjectPath() {
        return projectPath;
    }

    public void setProjectPath(String projectPath) {
        this.projectPath = projectPath;
    }

    public String getRepoUrl() {
        return repoUrl;
    }

    public void setRepoUrl(String repoUrl) {
        this.repoUrl = repoUrl;
    }

    public String getDefaultBranch() {
        return defaultBranch;
    }

    public void setDefaultBranch(String defaultBranch) {
        this.defaultBranch = defaultBranch;
    }

    public String getBuildDir() {
        return buildDir;
    }

    public void setBuildDir(String buildDir) {
        this.buildDir = buildDir;
    }

    public String getDockerfile() {
        return dockerfile;
    }

    public void setDockerfile(String dockerfile) {
        this.dockerfile = dockerfile;
    }

    public String getRegistry() {
        return registry;
    }

    public void setRegistry(String registry) {
        this.registry = registry;
    }

    public Long getRegistryConfigId() {
        return registryConfigId;
    }

    public void setRegistryConfigId(Long registryConfigId) {
        this.registryConfigId = registryConfigId;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    public String getEnvName() {
        return envName;
    }

    public void setEnvName(String envName) {
        this.envName = envName;
    }

    public Integer getEdgePort() {
        return edgePort;
    }

    public void setEdgePort(Integer edgePort) {
        this.edgePort = edgePort;
    }

    public boolean isPushImage() {
        return pushImage;
    }

    public void setPushImage(boolean pushImage) {
        this.pushImage = pushImage;
    }

    public String getSmokePath() {
        return smokePath;
    }

    public void setSmokePath(String smokePath) {
        this.smokePath = smokePath;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
