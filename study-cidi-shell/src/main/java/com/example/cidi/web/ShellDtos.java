package com.example.cidi.web;

import java.util.List;
import java.util.Map;

/**
 * 接口出参定义，字段均为前端直接使用。
 */
public final class ShellDtos {

    private ShellDtos() {
    }

    /** 全局配置：根路径、当前环境、各环境脚本、可清理的 pid 文件、登录账号 */
    public record ConfigVO(String rootPath, boolean exists, String platform, List<String> platforms,
                           Map<String, Map<String, String>> scripts, Map<String, String> moduleLabels,
                           List<String> pidFiles, String username) {
    }

    /** 模块（根路径下一级目录） */
    public record ModuleVO(String name, String label, String path, int serviceCount) {
    }

    /** 目录项（一个服务），scripts 中值为 null 表示当前环境缺少该脚本 */
    public record DirItem(String name, String path, int fileCount, Map<String, String> scripts) {
    }

    /** 目录列表 */
    public record ListVO(String path, String parent, List<DirItem> dirs) {
    }

    /** 服务详情 */
    public record DetailVO(String path, String name, String parent, String platform,
                           Map<String, String> scripts) {
    }

    /** 脚本执行 / 删除 pid 结果 */
    public record ActionVO(String action, String script, String platform, boolean success,
                           int exitCode, long durationMs, String output) {
    }
}
