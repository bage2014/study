package com.example.cidi.config;

import javax.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 页面保存的配置持久化到当前应用目录下的 config.yml，启动时自动加载。
 */
@Component
public class ConfigStore {

    private static final Logger LOG = LoggerFactory.getLogger(ConfigStore.class);

    private static final String ROOT_KEY = "cidi-shell";

    private static final Set<String> SUPPORTED_PLATFORMS =
            new HashSet<>(Arrays.asList("linux", "windows", "mac"));

    private final ShellConfig config;

    private final Path file = Paths.get("config.yml").toAbsolutePath().normalize();

    public ConfigStore(ShellConfig config) {
        this.config = config;
    }

    public String filePath() {
        return file.toString();
    }

    /** 启动时把 config.yml 里保存的配置覆盖到内存配置上 */
    @PostConstruct
    public void load() {
        if (!Files.isRegularFile(file)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Object loaded = loadYaml().load(reader);
            if (!(loaded instanceof Map<?, ?>)) {
                LOG.warn("配置文件格式不正确，已忽略：{}", file);
                return;
            }
            Map<String, Object> data = asMap(((Map<?, ?>) loaded).get(ROOT_KEY));
            if (data == null) {
                return;
            }
            String rootPath = text(data.get("root-path"));
            if (rootPath != null && !rootPath.trim().isEmpty()) {
                config.setRootPath(rootPath);
            }
            String platform = text(data.get("platform"));
            if (platform != null) {
                String value = platform.toLowerCase(Locale.ROOT);
                if (SUPPORTED_PLATFORMS.contains(value)) {
                    config.setPlatform(value);
                } else {
                    LOG.warn("配置文件中的执行环境不受支持，已忽略：{}", platform);
                }
            }
            Object timeout = data.get("timeout-seconds");
            if (timeout instanceof Number && ((Number) timeout).intValue() > 0) {
                config.setTimeoutSeconds(((Number) timeout).intValue());
            }
            String defaultArg = text(data.get("default-arg"));
            if (defaultArg != null) {
                config.setDefaultArg(defaultArg);
            }
            List<String> pidFiles = textList(data.get("pid-files"));
            if (!pidFiles.isEmpty()) {
                config.setPidFiles(pidFiles);
            }
            Map<String, Map<String, String>> scripts = scriptMap(data.get("scripts"));
            if (!scripts.isEmpty()) {
                config.setScripts(scripts);
            }
            // config.yml 可能只写了部分环境/操作，缺失项用内置默认值补齐
            config.applyDefaults();
            LOG.info("已加载持久化配置：{}", file);
        } catch (IOException e) {
            LOG.warn("读取配置文件失败，已忽略：{}，原因：{}", file, e.getMessage());
        }
    }

    /** 把当前内存配置写回 config.yml */
    public void save() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("root-path", config.getRootPath());
        data.put("platform", config.getPlatform());
        data.put("timeout-seconds", config.getTimeoutSeconds());
        data.put("default-arg", config.getDefaultArg());
        data.put("scripts", config.getScripts());
        data.put("pid-files", config.getPidFiles());
        Map<String, Object> root = new LinkedHashMap<>();
        root.put(ROOT_KEY, data);

        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write("# 服务管理台持久化配置，由页面保存生成，可直接手工修改后重启生效\n");
            dumpYaml().dump(root, writer);
        } catch (IOException e) {
            throw new IllegalStateException("配置保存失败：" + e.getMessage(), e);
        }
        LOG.info("配置已保存：{}", file);
    }

    private Yaml loadYaml() {
        return new Yaml(new SafeConstructor(new LoaderOptions()));
    }

    private Yaml dumpYaml() {
        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setIndent(2);
        return new Yaml(options);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> asMap(Object value) {
        return value instanceof Map<?, ?> ? (Map<String, Object>) value : null;
    }

    private String text(Object value) {
        return value == null ? null : String.valueOf(value).trim();
    }

    private List<String> textList(Object value) {
        List<String> result = new ArrayList<>();
        if (value instanceof List<?>) {
            for (Object item : (List<?>) value) {
                String text = text(item);
                if (text != null && !text.trim().isEmpty()) {
                    result.add(text);
                }
            }
        }
        return result;
    }

    private Map<String, Map<String, String>> scriptMap(Object value) {
        Map<String, Map<String, String>> result = new LinkedHashMap<>();
        Map<String, Object> environments = asMap(value);
        if (environments == null) {
            return result;
        }
        environments.forEach((environment, scripts) -> {
            Map<String, Object> actions = asMap(scripts);
            if (actions == null) {
                return;
            }
            Map<String, String> names = new LinkedHashMap<>();
            actions.forEach((action, scriptName) -> {
                String text = text(scriptName);
                if (text != null && !text.trim().isEmpty()) {
                    names.put(action, text);
                }
            });
            if (!names.isEmpty()) {
                result.put(environment, names);
            }
        });
        return result;
    }
}
