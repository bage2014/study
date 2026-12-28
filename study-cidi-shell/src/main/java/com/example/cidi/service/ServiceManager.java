package com.example.cidi.service;

import com.example.cidi.config.ShellConfig;
import com.example.cidi.support.OperationLogger;
import com.example.cidi.web.ShellDtos;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * 服务目录的浏览、启停与 pid 清理，所有路径都是相对根路径的相对路径。
 * 目录约定：根路径/模块/服务/<start|stop|restart 脚本>。
 */
@Service
public class ServiceManager {

    private static final Set<String> SUPPORTED_PLATFORMS =
            new LinkedHashSet<>(List.of("linux", "windows", "mac"));

    /** 页面上的"删除PID"操作标识，不对应脚本文件 */
    public static final String ACTION_DELETE_PID = "delete-pid";

    private final ShellConfig config;
    private final ShellExecutor executor;
    private final OperationLogger operationLogger;

    public ServiceManager(ShellConfig config, ShellExecutor executor, OperationLogger operationLogger) {
        this.config = config;
        this.executor = executor;
        this.operationLogger = operationLogger;
    }

    public ShellDtos.ConfigVO currentConfig() {
        return new ShellDtos.ConfigVO(config.getRootPath(), rootExists(), config.getPlatform(),
                new ArrayList<>(SUPPORTED_PLATFORMS), config.getScripts(), config.getModuleLabels(),
                config.getPidFiles(), operationLogger.currentUser());
    }

    /** 运行时修改根路径与执行环境，均不落盘，重启后以配置文件为准 */
    public ShellDtos.ConfigVO updateConfig(String rootPath, String platform) {
        if (rootPath != null && !rootPath.isBlank()) {
            String value = rootPath.trim();
            config.setRootPath(value);
            operationLogger.success("CONFIG_ROOT_PATH", value, "exists=" + rootExists());
        }
        if (platform != null && !platform.isBlank()) {
            String value = platform.trim().toLowerCase(Locale.ROOT);
            if (!SUPPORTED_PLATFORMS.contains(value)) {
                throw new IllegalArgumentException("不支持的环境：" + platform);
            }
            config.setPlatform(value);
            operationLogger.success("CONFIG_PLATFORM", value, "scripts=" + config.scriptNames(value));
        }
        return currentConfig();
    }

    /** 模块列表，即根路径下的一级目录 */
    public List<ShellDtos.ModuleVO> modules() {
        Path root = root();
        if (!Files.isDirectory(root)) {
            throw new IllegalStateException("根路径不存在或不是目录：" + root);
        }
        try (Stream<Path> stream = Files.list(root)) {
            return stream.filter(Files::isDirectory)
                    .sorted(Comparator.comparing(path -> path.getFileName().toString().toLowerCase(Locale.ROOT)))
                    .map(path -> {
                        String name = path.getFileName().toString();
                        return new ShellDtos.ModuleVO(name, labelOf(name), relative(path), countDirs(path));
                    })
                    .toList();
        } catch (IOException e) {
            throw new IllegalStateException("读取根目录失败：" + e.getMessage(), e);
        }
    }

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
            throw new IllegalStateException("服务目录不存在：" + display(relativePath));
        }
        return new ShellDtos.DetailVO(normalize(relativePath), dir.getFileName().toString(),
                parentOf(relativePath), config.getPlatform(), scriptStatus(dir));
    }

    public ShellDtos.ActionVO action(String relativePath, String action) {
        String key = action == null ? "" : action.trim().toLowerCase(Locale.ROOT);
        if (ACTION_DELETE_PID.equals(key)) {
            return deletePid(relativePath);
        }
        String platform = config.getPlatform();
        String target = normalize(relativePath);
        try {
            String scriptName = config.scriptNames(platform).get(key);
            if (scriptName == null || scriptName.isBlank()) {
                throw new IllegalArgumentException("当前环境（" + platform + "）未配置操作：" + action);
            }
            Path serviceDir = resolve(relativePath);
            if (!Files.isDirectory(serviceDir)) {
                throw new IllegalStateException("服务目录不存在：" + display(relativePath));
            }
            Path script = serviceDir.resolve(scriptName).normalize();
            if (!script.startsWith(serviceDir)) {
                throw new IllegalArgumentException("脚本配置不合法：" + scriptName);
            }
            if (!Files.isRegularFile(script)) {
                throw new IllegalStateException("未找到脚本：" + scriptName);
            }

            ShellExecutor.ExecResult result = executor.run(script, platform);
            String detail = "platform=" + platform + " script=" + scriptName
                    + " exitCode=" + result.exitCode() + " durationMs=" + result.durationMs()
                    + " command=" + result.command();
            if (result.exitCode() == 0) {
                operationLogger.success(key.toUpperCase(Locale.ROOT), target, detail);
            } else {
                operationLogger.failure(key.toUpperCase(Locale.ROOT), target,
                        detail + " output=" + result.output());
            }
            return new ShellDtos.ActionVO(key, scriptName, platform, result.exitCode() == 0,
                    result.exitCode(), result.durationMs(), result.output());
        } catch (RuntimeException e) {
            operationLogger.failure(key.toUpperCase(Locale.ROOT), target,
                    "platform=" + platform + " error=" + e.getMessage());
            throw e;
        }
    }

    /** 删除服务目录下配置的 pid 文件（默认 *.pid），启停脚本不会被误删 */
    private ShellDtos.ActionVO deletePid(String relativePath) {
        String target = normalize(relativePath);
        String patterns = String.join(" / ", config.getPidFiles());
        try {
            Path serviceDir = resolve(relativePath);
            if (!Files.isDirectory(serviceDir)) {
                throw new IllegalStateException("服务目录不存在：" + display(relativePath));
            }
            List<Path> matched = new ArrayList<>();
            try (Stream<Path> stream = Files.list(serviceDir)) {
                stream.filter(path -> matchesPidPattern(path)).forEach(matched::add);
            }
            if (matched.isEmpty()) {
                String output = "未发现 pid 文件（" + patterns + "）";
                operationLogger.success("DELETE_PID", target, "pattern=" + patterns + " deleted=0");
                return new ShellDtos.ActionVO(ACTION_DELETE_PID, patterns, config.getPlatform(),
                        true, 0, 0L, output);
            }
            StringBuilder output = new StringBuilder();
            for (Path file : matched) {
                Files.delete(file);
                output.append("已删除：").append(file.getFileName()).append('\n');
            }
            operationLogger.success("DELETE_PID", target,
                    "pattern=" + patterns + " deleted=" + matched.size() + " files=" + matched);
            return new ShellDtos.ActionVO(ACTION_DELETE_PID, patterns, config.getPlatform(),
                    true, 0, 0L, output.toString());
        } catch (IOException e) {
            operationLogger.failure("DELETE_PID", target, "pattern=" + patterns + " error=" + e.getMessage());
            throw new IllegalStateException("删除 pid 文件失败：" + e.getMessage(), e);
        } catch (RuntimeException e) {
            operationLogger.failure("DELETE_PID", target, "pattern=" + patterns + " error=" + e.getMessage());
            throw e;
        }
    }

    private boolean matchesPidPattern(Path path) {
        if (!Files.isRegularFile(path)) {
            return false;
        }
        String fileName = path.getFileName().toString();
        if (isScriptFile(fileName)) {
            return false;
        }
        return config.getPidFiles().stream()
                .filter(pattern -> pattern != null && !pattern.isBlank())
                .anyMatch(pattern -> matchPattern(pattern.trim(), fileName));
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

    private Map<String, String> scriptStatus(Path serviceDir) {
        Map<String, String> status = new LinkedHashMap<>();
        config.scriptNames(config.getPlatform()).forEach((action, scriptName) -> {
            boolean exists = scriptName != null && !scriptName.isBlank()
                    && Files.isRegularFile(serviceDir.resolve(scriptName));
            status.put(action, exists ? scriptName : null);
        });
        return status;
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

    private int countDirs(Path dir) {
        try (Stream<Path> stream = Files.list(dir)) {
            return (int) stream.filter(Files::isDirectory).count();
        } catch (IOException e) {
            return 0;
        }
    }

    private String labelOf(String moduleName) {
        String label = config.getModuleLabels().get(moduleName);
        return label == null || label.isBlank() ? moduleName : label;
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
