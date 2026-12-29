package com.example.cidi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 脚本执行相关配置，统一收敛在这里，方便后续迁移到配置中心。
 */
@ConfigurationProperties(prefix = "cidi-shell")
public class ShellConfig {

    /** 应用根路径，页面上的所有路径均相对于该目录 */
    private String rootPath = "/data/avpbc";

    /** 当前执行环境：linux / windows / mac，页面可运行时切换 */
    private String platform = "linux";

    /** 单个脚本执行超时时间（秒） */
    private int timeoutSeconds = 60;

    /** 启动脚本默认入参，整串原样作为一个参数传给脚本，如 version=1.1.3-SNAPSHOT.jar，也可只写 1.1.3-SNAPSHOT.jar */
    private String defaultArg = "version=1.1.3-SNAPSHOT.jar";

    /** 环境 -> (操作 -> 脚本文件名)，脚本文件名相对应用目录，内置各环境默认值 */
    private Map<String, Map<String, String>> scripts = defaultScripts();

    /** 允许"删除PID"按钮清理的文件（相对应用目录，支持 * 通配与 {name} 应用名占位），脚本始终不可删除 */
    private List<String> pidFiles = new ArrayList<>(Collections.singletonList("{name}.pid"));

    /** 各环境默认脚本名 */
    public static Map<String, Map<String, String>> defaultScripts() {
        Map<String, Map<String, String>> defaults = new LinkedHashMap<>();
        defaults.put("linux", scriptPair("start-service.sh", "stop-service.sh"));
        defaults.put("mac", scriptPair("start-service.sh", "stop-service.sh"));
        defaults.put("windows", scriptPair("start-service.bat", "stop-service.bat"));
        return defaults;
    }

    private static Map<String, String> scriptPair(String start, String stop) {
        Map<String, String> pair = new LinkedHashMap<>();
        pair.put("start", start);
        pair.put("stop", stop);
        return pair;
    }

    /** 补齐缺失项，保证页面配置弹层始终展示默认值而不是空输入框 */
    public void applyDefaults() {
        if (rootPath == null || rootPath.trim().isEmpty()) {
            rootPath = "/data/avpbc";
        }
        if (platform == null || platform.trim().isEmpty()) {
            platform = "linux";
        }
        if (timeoutSeconds <= 0) {
            timeoutSeconds = 60;
        }
        defaultArg = defaultArg == null ? "version=1.1.3-SNAPSHOT.jar" : defaultArg.trim();
        if (pidFiles == null || pidFiles.isEmpty()) {
            pidFiles = new ArrayList<>(Collections.singletonList("{name}.pid"));
        }
        Map<String, Map<String, String>> merged = new LinkedHashMap<>();
        for (Map.Entry<String, Map<String, String>> entry : defaultScripts().entrySet()) {
            Map<String, String> values = new LinkedHashMap<>(entry.getValue());
            Map<String, String> current = scripts == null ? null : scripts.get(entry.getKey());
            if (current != null) {
                for (Map.Entry<String, String> item : current.entrySet()) {
                    if (item.getValue() != null && !item.getValue().trim().isEmpty()) {
                        values.put(item.getKey(), item.getValue());
                    }
                }
            }
            merged.put(entry.getKey(), values);
        }
        if (scripts != null) {
            for (Map.Entry<String, Map<String, String>> entry : scripts.entrySet()) {
                if (!merged.containsKey(entry.getKey()) && entry.getValue() != null) {
                    merged.put(entry.getKey(), entry.getValue());
                }
            }
        }
        scripts = merged;
    }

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

    public String getDefaultArg() {
        return defaultArg;
    }

    public void setDefaultArg(String defaultArg) {
        this.defaultArg = defaultArg;
    }

    public Map<String, Map<String, String>> getScripts() {
        return scripts;
    }

    public void setScripts(Map<String, Map<String, String>> scripts) {
        this.scripts = scripts;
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
        return names == null ? Collections.<String, String>emptyMap() : names;
    }
}
