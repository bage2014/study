package com.example.cidi.release.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 发布平台的全部可调配置集中在此，便于后续迁移到配置中心或支持动态刷新。
 */
@ConfigurationProperties(prefix = "release")
public class ReleaseConfig {

    private String dataDir = "./data";
    /** 宿主机上的数据目录，作为 docker 卷/绑定挂载的源；为空时与 dataDir 相同 */
    private String hostDataDir = "";
    /** 嵌套容器（maven）内的数据目录；为空时与 dataDir 相同 */
    private String containerDataDir = "";
    private String workspaceRoot = "./data/workspace";
    private String stackRoot = "./data/stacks";
    private String logRoot = "./data/logs";
    private String templateDir = "../config/templates";
    private String hostAddress = "127.0.0.1";
    private String adminUsername = "admin";
    private String adminPassword = "admin12345";
    private int taskThreadCount = 2;

    private final Maven maven = new Maven();
    private final Git git = new Git();

    public String getDataDir() {
        return dataDir;
    }

    public void setDataDir(String dataDir) {
        this.dataDir = dataDir;
    }

    public String getHostDataDir() {
        return hostDataDir;
    }

    public void setHostDataDir(String hostDataDir) {
        this.hostDataDir = hostDataDir;
    }

    public String getContainerDataDir() {
        return containerDataDir;
    }

    public void setContainerDataDir(String containerDataDir) {
        this.containerDataDir = containerDataDir;
    }

    public String getWorkspaceRoot() {
        return workspaceRoot;
    }

    public void setWorkspaceRoot(String workspaceRoot) {
        this.workspaceRoot = workspaceRoot;
    }

    public String getStackRoot() {
        return stackRoot;
    }

    public void setStackRoot(String stackRoot) {
        this.stackRoot = stackRoot;
    }

    public String getLogRoot() {
        return logRoot;
    }

    public void setLogRoot(String logRoot) {
        this.logRoot = logRoot;
    }

    public String getTemplateDir() {
        return templateDir;
    }

    public void setTemplateDir(String templateDir) {
        this.templateDir = templateDir;
    }

    public String getHostAddress() {
        return hostAddress;
    }

    public void setHostAddress(String hostAddress) {
        this.hostAddress = hostAddress;
    }

    public String getAdminUsername() {
        return adminUsername;
    }

    public void setAdminUsername(String adminUsername) {
        this.adminUsername = adminUsername;
    }

    public String getAdminPassword() {
        return adminPassword;
    }

    public void setAdminPassword(String adminPassword) {
        this.adminPassword = adminPassword;
    }

    public int getTaskThreadCount() {
        return taskThreadCount;
    }

    public void setTaskThreadCount(int taskThreadCount) {
        this.taskThreadCount = taskThreadCount;
    }

    public Maven getMaven() {
        return maven;
    }

    public Git getGit() {
        return git;
    }

    public static class Maven {
        private String image = "maven:3.9.9-eclipse-temurin-21";
        private String repoVolume = "cidi-m2-cache";

        public String getImage() {
            return image;
        }

        public void setImage(String image) {
            this.image = image;
        }

        public String getRepoVolume() {
            return repoVolume;
        }

        public void setRepoVolume(String repoVolume) {
            this.repoVolume = repoVolume;
        }
    }

    public static class Git {
        private String command = "git";
        private int cloneDepth = 1;

        public String getCommand() {
            return command;
        }

        public void setCommand(String command) {
            this.command = command;
        }

        public int getCloneDepth() {
            return cloneDepth;
        }

        public void setCloneDepth(int cloneDepth) {
            this.cloneDepth = cloneDepth;
        }
    }
}
