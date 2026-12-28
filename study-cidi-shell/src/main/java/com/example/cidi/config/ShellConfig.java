package com.example.cidi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 脚本执行相关配置，统一收敛在这里，方便后续迁移到配置中心。
 */
@ConfigurationProperties(prefix = "cidi-shell")
public class ShellConfig {

    /** 服务根路径，页面上的所有路径均相对于该目录 */
    private String rootPath = "services";

    /** 当前执行环境：linux / windows / mac，页面可运行时切换 */
    private String platform = "linux";

    /** 单个脚本执行超时时间（秒） */
    private int timeoutSeconds = 60;

    /** 环境 -> (操作 -> 脚本文件名)，脚本文件名相对服务目录 */
    private Map<String, Map<String, String>> scripts = new LinkedHashMap<>();

    /** 模块目录名 -> 展示名称，未配置时直接使用目录名 */
    private Map<String, String> moduleLabels = new LinkedHashMap<>();

    /** 允许"删除PID"按钮清理的文件（相对服务目录，支持 * 通配），脚本始终不可删除 */
    private List<String> pidFiles = new ArrayList<>(List.of("*.pid"));

    public String getRootPath() {
        return rootPath;
    }

    public void setRootPath(String rootPath) {
        this.rootPath = rootPath;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(int timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    public Map<String, Map<String, String>> getScripts() {
        return scripts;
    }

    public void setScripts(Map<String, Map<String, String>> scripts) {
        this.scripts = scripts;
    }

    public Map<String, String> getModuleLabels() {
        return moduleLabels;
    }

    public void setModuleLabels(Map<String, String> moduleLabels) {
        this.moduleLabels = moduleLabels;
    }

    public List<String> getPidFiles() {
        return pidFiles;
    }

    public void setPidFiles(List<String> pidFiles) {
        this.pidFiles = pidFiles;
    }

    /** 指定环境下的操作脚本映射 */
    public Map<String, String> scriptNames(String platform) {
        Map<String, String> names = scripts.get(platform);
        return names == null ? Map.of() : names;
    }
}
