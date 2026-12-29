package com.bage.study.service.ops.service;

import com.bage.study.service.ops.config.ConfigStore;
import com.bage.study.service.ops.config.ShellConfig;
import com.bage.study.service.ops.support.OperationLogger;
import com.bage.study.service.ops.web.ShellDtos;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 应用目录的浏览、启停与 pid 清理，所有路径都是相对根路径的相对路径。
 * 目录约定：根路径/应用/<start-service.sh|stop-service.sh>，pid 文件默认 <应用名>.pid。
 */
@Service
public class ServiceManager {

    private static final Set<String> SUPPORTED_PLATFORMS =
            new LinkedHashSet<>(Arrays.asList("linux", "windows", "mac"));

    public static final String ACTION_START = "start";
    public static final String ACTION_STOP = "stop";

    /** 页面上的"删除PID"操作标识，不对应脚本文件 */
    public static final String ACTION_DELETE_PID = "delete-pid";

    /** pid 文件名配置里的应用名占位符 */
    private static final String APP_NAME_PLACEHOLDER = "{name}";

    private final ShellConfig config;
    private final ConfigStore configStore;
    private final ShellExecutor executor;
    private final OperationLogger operationLogger;

    public ServiceManager(ShellConfig config, ConfigStore configStore, ShellExecutor executor,
                          OperationLogger operationLogger) {
        this.config = config;
        this.configStore = configStore;
        this.executor = executor;
        this.operationLogger = operationLogger;
    }

    public ShellDtos.ConfigVO currentConfig() {
        config.applyDefaults();
        return new ShellDtos.ConfigVO(config.getRootPath(), rootExists(), config.getPlatform(),
                new ArrayList<>(SUPPORTED_PLATFORMS), config.getTimeoutSeconds(), config.getScripts(),
                config.getPidFiles(), configStore.filePath(), operationLogger.currentUser());
    }

    /** 修改配置并写入 config.yml，重启后依然生效 */
    public ShellDtos.ConfigVO updateConfig(String rootPath, String platform, Integer timeoutSeconds,
                                           List<String> pidFiles,
                                           Map<String, Map<String, String>> scripts) {
        List<String> changes = new ArrayList<>();
        if (rootPath != null && !rootPath.trim().isEmpty()) {
            String value = rootPath.trim();
            config.setRootPath(value);
            changes.add("rootPath=" + value);
        }
        if (platform != null && !platform.trim().isEmpty()) {
            String value = platform.trim().toLowerCase(Locale.ROOT);
            if (!SUPPORTED_PLATFORMS.contains(value)) {
                throw new IllegalArgumentException("不支持的环境：" + platform);
            }
            config.setPlatform(value);
            changes.add("platform=" + value);
        }
        if (timeoutSeconds != null) {
            if (timeoutSeconds <= 0) {
                throw new IllegalArgumentException("超时时间必须大于 0 秒");
            }
            config.setTimeoutSeconds(timeoutSeconds);
            changes.add("timeoutSeconds=" + timeoutSeconds);
        }
        if (pidFiles != null) {
            List<String> cleaned = pidFiles.stream()
                    .filter(pattern -> pattern != null && !pattern.trim().isEmpty())
                    .map(String::trim)
                    .collect(Collectors.toList());
            if (cleaned.isEmpty()) {
                throw new IllegalArgumentException("PID 文件规则不能为空");
            }
            config.setPidFiles(new ArrayList<>(cleaned));
            changes.add("pidFiles=" + cleaned);
        }
        if (scripts != null && !scripts.isEmpty()) {
            Map<String, Map<String, String>> cleaned = new LinkedHashMap<>();
            scripts.forEach((environment, actions) -> {
                String key = environment == null ? "" : environment.trim().toLowerCase(Locale.ROOT);
                if (!SUPPORTED_PLATFORMS.contains(key)) {
                    throw new IllegalArgumentException("不支持的环境：" + environment);
                }
                Map<String, String> names = new LinkedHashMap<>();
                if (actions != null) {
                    actions.forEach((action, scriptName) -> {
                        if (scriptName != null && !scriptName.trim().isEmpty()) {
                            names.put(action.trim().toLowerCase(Locale.ROOT), scriptName.trim());
                        }
                    });
                }
                if (!names.isEmpty()) {
                    cleaned.put(key, names);
                }
            });
            config.setScripts(cleaned);
            changes.add("scripts=" + cleaned);
        }
        // 未填写的环境/操作补齐默认值，避免保存后配置弹层出现空输入框
        config.applyDefaults();
        if (!changes.isEmpty()) {
            configStore.save();
            operationLogger.success("CONFIG_SAVE", "-",
                    "file=" + configStore.filePath() + " exists=" + rootExists()
                            + " " + String.join(" ", changes));
        }
        return currentConfig();
    }

    /** 应用列表，即根路径下的一级目录 */
    public ShellDtos.ListVO list(String relativePath) {
        Path dir = resolve(relativePath);
        if (!Files.isDirectory(dir)) {
            throw new IllegalStateException("目录不存在：" + display(relativePath));
        }
        List<ShellDtos.DirItem> dirs = new ArrayList<>();
        try (Stream<Path> stream = Files.list(dir)) {
            stream.filter(Files::isDirectory)
                    .sorted(Comparator.comparing(path -> path.getFileName().toString().toLowerCase(Locale.ROOT)))
                    .forEach(path -> dirs.add(toDirItem(path)));
        } catch (IOException e) {
            throw new IllegalStateException("读取目录失败：" + e.getMessage(), e);
        }
        return new ShellDtos.ListVO(normalize(relativePath), parentOf(relativePath), dirs);
    }

    public ShellDtos.DetailVO detail(String relativePath) {
        Path dir = resolve(relativePath);
        if (!Files.isDirectory(dir)) {
            throw new IllegalStateException("应用目录不存在：" + display(relativePath));
        }
        List<Path> pidPaths = pidPathsOf(dir);
        List<String> pidNames = pidPaths.stream()
                .map(path -> path.getFileName().toString())
                .collect(Collectors.toList());
        List<String> pidAbsolutePaths = pidPaths.stream()
                .map(path -> path.toAbsolutePath().toString())
                .collect(Collectors.toList());
        return new ShellDtos.DetailVO(normalize(relativePath), dir.getFileName().toString(),
                parentOf(relativePath), config.getPlatform(), scriptStatus(dir), scriptPaths(dir),
                pidNames, pidAbsolutePaths);
    }

    /** 应用目录下当前存在的 pid 文件，供页面判断"删除PID"是否可点及展示完整路径 */
    private List<Path> pidPathsOf(Path serviceDir) {
        List<Path> files = new ArrayList<>();
        List<String> patterns = pidPatterns(serviceDir);
        try (Stream<Path> stream = Files.list(serviceDir)) {
            stream.filter(path -> matchesPidPattern(patterns, path))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .forEach(files::add);
        } catch (IOException ignored) {
            // 目录不可读时按无 pid 文件处理
        }
        return files;
    }

    public ShellDtos.ActionVO action(String relativePath, String action, String scriptPath,
                                     List<String> pidFilePaths) {
        String key = action == null ? "" : action.trim().toLowerCase(Locale.ROOT);
        if (ACTION_DELETE_PID.equals(key)) {
            return deletePid(relativePath, pidFilePaths);
        }
        String platform = config.getPlatform();
        String target = normalize(relativePath);
        try {
            Path serviceDir = resolve(relativePath);
            if (!Files.isDirectory(serviceDir)) {
                throw new IllegalStateException("应用目录不存在：" + display(relativePath));
            }
            Path script;
            if (scriptPath != null && !scriptPath.trim().isEmpty()) {
                script = absoluteRegularFile(scriptPath, "脚本");
            } else {
                Map<String, String> names = config.scriptNames(platform);
                String scriptName = names.get(key);
                if (scriptName == null || scriptName.trim().isEmpty()) {
                    throw new IllegalArgumentException("当前环境（" + platform + "）未配置操作：" + action);
                }
                script = scriptOf(serviceDir, scriptName);
            }
            return runSingle(key, script, target, platform);
        } catch (RuntimeException e) {
            operationLogger.failure(key.toUpperCase(Locale.ROOT), target,
                    "platform=" + platform + " error=" + e.getMessage());
            throw e;
        }
    }

    private ShellDtos.ActionVO runSingle(String key, Path script, String target, String platform) {
        ShellExecutor.ExecResult result = executor.run(script, platform);
        String detail = "platform=" + platform + " script=" + script
                + " exitCode=" + result.exitCode() + " durationMs=" + result.durationMs()
                + " command=" + result.command();
        if (result.exitCode() == 0) {
            operationLogger.success(key.toUpperCase(Locale.ROOT), target, detail);
        } else {
            operationLogger.failure(key.toUpperCase(Locale.ROOT), target,
                    detail + " output=" + result.output());
        }
        return new ShellDtos.ActionVO(key, script.toString(), platform, result.exitCode() == 0,
                result.exitCode(), result.durationMs(), result.output());
    }

    private Path scriptOf(Path serviceDir, String scriptName) {
        Path script = serviceDir.resolve(scriptName).normalize();
        if (!script.startsWith(serviceDir)) {
            throw new IllegalArgumentException("脚本配置不合法：" + scriptName);
        }
        if (!Files.isRegularFile(script)) {
            throw new IllegalStateException("未找到脚本：" + scriptName);
        }
        return script;
    }

    /** 校验页面编辑后提交的完整文件路径 */
    private Path absoluteRegularFile(String value, String fileType) {
        Path file = Paths.get(value.trim());
        if (!file.isAbsolute()) {
            throw new IllegalArgumentException(fileType + "路径必须是完整路径：" + value);
        }
        file = file.toAbsolutePath().normalize();
        if (!Files.isRegularFile(file)) {
            throw new IllegalStateException("未找到" + fileType + "：" + file);
        }
        return file;
    }

    /** 删除默认匹配或页面明确指定的 pid 文件，启停脚本不会被误删 */
    private ShellDtos.ActionVO deletePid(String relativePath, List<String> pidFilePaths) {
        String target = normalize(relativePath);
        try {
            Path serviceDir = resolve(relativePath);
            if (!Files.isDirectory(serviceDir)) {
                throw new IllegalStateException("应用目录不存在：" + display(relativePath));
            }
            List<Path> matched = new ArrayList<>();
            String selection;
            String resultTarget;
            if (pidFilePaths == null) {
                List<String> patterns = pidPatterns(serviceDir);
                resultTarget = patterns.isEmpty() ? "(未配置)" : String.join(" / ", patterns);
                selection = "pattern=" + resultTarget;
                try (Stream<Path> stream = Files.list(serviceDir)) {
                    stream.filter(path -> matchesPidPattern(patterns, path)).forEach(matched::add);
                }
            } else {
                if (pidFilePaths.isEmpty()) {
                    throw new IllegalArgumentException("PID 文件完整路径不能为空");
                }
                Set<Path> uniquePaths = new LinkedHashSet<>();
                for (String pidFilePath : pidFilePaths) {
                    if (pidFilePath == null || pidFilePath.trim().isEmpty()) {
                        throw new IllegalArgumentException("PID 文件完整路径不能为空");
                    }
                    Path file = absoluteRegularFile(pidFilePath, "PID 文件");
                    if (isScriptFile(file.getFileName().toString())) {
                        throw new IllegalArgumentException("启停脚本不可删除：" + file);
                    }
                    uniquePaths.add(file);
                }
                matched.addAll(uniquePaths);
                resultTarget = matched.stream().map(Path::toString).collect(Collectors.joining(" / "));
                selection = "customPaths=true";
            }
            if (matched.isEmpty()) {
                operationLogger.success("DELETE_PID", target, selection + " deleted=0");
                return new ShellDtos.ActionVO(ACTION_DELETE_PID, resultTarget, config.getPlatform(),
                        true, 0, 0L, "未发现 pid 文件（" + resultTarget + "）");
            }
            StringBuilder output = new StringBuilder();
            for (Path file : matched) {
                Files.delete(file);
                output.append("已删除：").append(file).append('\n');
            }
            operationLogger.success("DELETE_PID", target,
                    selection + " deleted=" + matched.size() + " files=" + matched);
            return new ShellDtos.ActionVO(ACTION_DELETE_PID, resultTarget, config.getPlatform(),
                    true, 0, 0L, output.toString());
        } catch (IOException e) {
            operationLogger.failure("DELETE_PID", target, "error=" + e.getMessage());
            throw new IllegalStateException("删除 pid 文件失败：" + e.getMessage(), e);
        } catch (RuntimeException e) {
            operationLogger.failure("DELETE_PID", target, "error=" + e.getMessage());
            throw e;
        }
    }

    /** 把 pid 文件配置里的 {name} 替换成应用目录名 */
    private List<String> pidPatterns(Path serviceDir) {
        String appName = serviceDir.getFileName().toString();
        return config.getPidFiles().stream()
                .filter(pattern -> pattern != null && !pattern.trim().isEmpty())
                .map(pattern -> pattern.trim().replace(APP_NAME_PLACEHOLDER, appName))
                .collect(Collectors.toList());
    }

    private boolean matchesPidPattern(List<String> patterns, Path path) {
        if (!Files.isRegularFile(path)) {
            return false;
        }
        String fileName = path.getFileName().toString();
        if (isScriptFile(fileName)) {
            return false;
        }
        return patterns.stream().anyMatch(pattern -> matchPattern(pattern, fileName));
    }

    /** 把相对路径解析到根路径下，并拦截目录穿越 */
    private Path resolve(String relativePath) {
        Path root = root();
        Path target = root;
        String relative = normalize(relativePath);
        if (!relative.isEmpty()) {
            for (String segment : relative.split("/")) {
                if (segment.isEmpty() || ".".equals(segment)) {
                    continue;
                }
                if ("..".equals(segment)) {
                    throw new IllegalArgumentException("路径不允许包含 ..：" + relativePath);
                }
                target = target.resolve(segment);
            }
        }
        target = target.normalize();
        if (!target.startsWith(root)) {
            throw new IllegalArgumentException("路径越界：" + relativePath);
        }
        return target;
    }

    private Path root() {
        return Paths.get(config.getRootPath()).toAbsolutePath().normalize();
    }

    private boolean rootExists() {
        return Files.isDirectory(root());
    }

    /** 当前环境下每个操作对应的脚本，值为 null 表示缺少该脚本 */
    private Map<String, String> scriptStatus(Path serviceDir) {
        Map<String, String> status = new LinkedHashMap<>();
        config.scriptNames(config.getPlatform())
                .forEach((action, scriptName) ->
                        status.put(action, scriptExists(serviceDir, scriptName) ? scriptName : null));
        return status;
    }

    /** 当前环境下已存在脚本的完整路径，作为确认弹框的默认可编辑值 */
    private Map<String, String> scriptPaths(Path serviceDir) {
        Map<String, String> paths = new LinkedHashMap<>();
        config.scriptNames(config.getPlatform()).forEach((action, scriptName) -> {
            if (scriptExists(serviceDir, scriptName)) {
                paths.put(action, serviceDir.resolve(scriptName).normalize().toAbsolutePath().toString());
            }
        });
        return paths;
    }

    private boolean scriptExists(Path serviceDir, String scriptName) {
        return scriptName != null && !scriptName.trim().isEmpty()
                && Files.isRegularFile(serviceDir.resolve(scriptName).normalize());
    }

    private ShellDtos.DirItem toDirItem(Path path) {
        return new ShellDtos.DirItem(path.getFileName().toString(), relative(path),
                countFiles(path), scriptStatus(path));
    }

    private boolean isScriptFile(String fileName) {
        return config.getScripts().values().stream()
                .filter(scripts -> scripts != null)
                .flatMap(scripts -> scripts.values().stream())
                .anyMatch(script -> script != null && script.equalsIgnoreCase(fileName));
    }

    private boolean matchPattern(String pattern, String fileName) {
        try {
            return FileSystems.getDefault()
                    .getPathMatcher("glob:" + pattern.toLowerCase(Locale.ROOT))
                    .matches(Paths.get(fileName.toLowerCase(Locale.ROOT)));
        } catch (Exception e) {
            return false;
        }
    }

    private int countFiles(Path dir) {
        try (Stream<Path> stream = Files.list(dir)) {
            return (int) stream.filter(path -> !Files.isDirectory(path)).count();
        } catch (IOException e) {
            return 0;
        }
    }

    private String relative(Path path) {
        return root().relativize(path).toString().replace('\\', '/');
    }

    private String normalize(String relativePath) {
        return relativePath == null ? "" : relativePath.trim().replace('\\', '/');
    }

    private String parentOf(String relativePath) {
        String relative = normalize(relativePath);
        if (relative.isEmpty()) {
            return null;
        }
        int index = relative.lastIndexOf('/');
        return index <= 0 ? "" : relative.substring(0, index);
    }

    private String display(String relativePath) {
        String relative = normalize(relativePath);
        return relative.isEmpty() ? "/" : relative;
    }
}
