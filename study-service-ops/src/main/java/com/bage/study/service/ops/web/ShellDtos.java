package com.bage.study.service.ops.web;

import java.util.List;
import java.util.Map;

/**
 * 接口出参定义，字段均为前端直接使用。
 */
public final class ShellDtos {

    private ShellDtos() {
    }

    /** 全局配置：根路径、当前环境、超时、各环境脚本、pid 规则、配置文件位置、登录账号 */
    public static final class ConfigVO {

        public final String rootPath;
        public final boolean exists;
        public final String platform;
        public final List<String> platforms;
        public final int timeoutSeconds;
        public final Map<String, Map<String, String>> scripts;
        public final List<String> pidFiles;
        public final String configFile;
        public final String username;

        public ConfigVO(String rootPath, boolean exists, String platform, List<String> platforms,
                        int timeoutSeconds, Map<String, Map<String, String>> scripts,
                        List<String> pidFiles, String configFile, String username) {
            this.rootPath = rootPath;
            this.exists = exists;
            this.platform = platform;
            this.platforms = platforms;
            this.timeoutSeconds = timeoutSeconds;
            this.scripts = scripts;
            this.pidFiles = pidFiles;
            this.configFile = configFile;
            this.username = username;
        }
    }

    /** 目录项（一个应用），scripts 中值为 null 表示当前环境缺少该脚本 */
    public static final class DirItem {

        public final String name;
        public final String path;
        public final int fileCount;
        public final Map<String, String> scripts;

        public DirItem(String name, String path, int fileCount, Map<String, String> scripts) {
            this.name = name;
            this.path = path;
            this.fileCount = fileCount;
            this.scripts = scripts;
        }
    }

    /** 目录列表 */
    public static final class ListVO {

        public final String path;
        public final String parent;
        public final List<DirItem> dirs;

        public ListVO(String path, String parent, List<DirItem> dirs) {
            this.path = path;
            this.parent = parent;
            this.dirs = dirs;
        }
    }

    /** 应用详情，包含当前存在的脚本与 pid 文件及其完整路径 */
    public static final class DetailVO {

        public final String path;
        public final String name;
        public final String parent;
        public final String platform;
        public final Map<String, String> scripts;
        public final Map<String, String> scriptPaths;
        public final List<String> pidFiles;
        public final List<String> pidFilePaths;

        public DetailVO(String path, String name, String parent, String platform,
                        Map<String, String> scripts, Map<String, String> scriptPaths,
                        List<String> pidFiles, List<String> pidFilePaths) {
            this.path = path;
            this.name = name;
            this.parent = parent;
            this.platform = platform;
            this.scripts = scripts;
            this.scriptPaths = scriptPaths;
            this.pidFiles = pidFiles;
            this.pidFilePaths = pidFilePaths;
        }
    }

    /** 脚本执行 / 删除 pid 结果 */
    public static final class ActionVO {

        public final String action;
        public final String script;
        public final String platform;
        public final boolean success;
        public final int exitCode;
        public final long durationMs;
        public final String output;

        public ActionVO(String action, String script, String platform, boolean success,
                        int exitCode, long durationMs, String output) {
            this.action = action;
            this.script = script;
            this.platform = platform;
            this.success = success;
            this.exitCode = exitCode;
            this.durationMs = durationMs;
            this.output = output;
        }
    }

    /** 一条操作日志 */
    public static final class LogEntryVO {

        public final String time;
        public final String user;
        public final String ip;
        public final String result;
        public final String action;
        public final String app;
        public final String detail;

        public LogEntryVO(String time, String user, String ip, String result,
                          String action, String app, String detail) {
            this.time = time;
            this.user = user;
            this.ip = ip;
            this.result = result;
            this.action = action;
            this.app = app;
            this.detail = detail;
        }
    }

    /** 操作日志查询结果，dates 为可选的近 7 天日期 */
    public static final class LogsVO {

        public final String date;
        public final String app;
        public final List<String> dates;
        public final List<LogEntryVO> items;

        public LogsVO(String date, String app, List<String> dates, List<LogEntryVO> items) {
            this.date = date;
            this.app = app;
            this.dates = dates;
            this.items = items;
        }
    }

    /** 日志清理预览 / 结果：保留近 keepDays 天，删除早于 cutoffDate 的日志文件 */
    public static final class LogCleanupVO {

        public final int keepDays;
        public final String cutoffDate;
        public final int count;
        public final long totalBytes;
        public final List<String> files;

        public LogCleanupVO(int keepDays, String cutoffDate, int count, long totalBytes, List<String> files) {
            this.keepDays = keepDays;
            this.cutoffDate = cutoffDate;
            this.count = count;
            this.totalBytes = totalBytes;
            this.files = files;
        }
    }
}
