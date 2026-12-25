package com.example.cidi.release.deploy;

import com.example.cidi.release.config.ReleaseConfig;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * 读取 config/templates 下的模板并做占位符替换，部署产物全部由模板生成。
 */
@Service
public class TemplateService {

    private final ReleaseConfig config;

    public TemplateService(ReleaseConfig config) {
        this.config = config;
    }

    public String render(String relativePath, Map<String, String> variables) {
        Path file = Path.of(config.getTemplateDir()).toAbsolutePath().normalize().resolve(relativePath);
        if (!Files.exists(file)) {
            throw new IllegalStateException("模板文件不存在：" + file);
        }
        try {
            String content = Files.readString(file, StandardCharsets.UTF_8);
            for (Map.Entry<String, String> entry : variables.entrySet()) {
                content = content.replace("{{" + entry.getKey() + "}}", entry.getValue());
            }
            return content;
        } catch (IOException e) {
            throw new IllegalStateException("读取模板失败：" + file + "，" + e.getMessage(), e);
        }
    }
}
