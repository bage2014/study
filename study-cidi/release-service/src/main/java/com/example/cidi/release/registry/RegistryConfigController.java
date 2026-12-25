package com.example.cidi.release.registry;

import com.example.cidi.release.project.ReleaseProjectRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/registry-configs")
public class RegistryConfigController {

    private final RegistryConfigRepository registryRepository;
    private final ReleaseProjectRepository projectRepository;

    public RegistryConfigController(RegistryConfigRepository registryRepository,
                                    ReleaseProjectRepository projectRepository) {
        this.registryRepository = registryRepository;
        this.projectRepository = projectRepository;
    }

    public record RegistryRequest(@NotBlank String name,
                                  @NotBlank String url,
                                  @NotBlank String username,
                                  String password) {
    }

    public record RegistryView(Long id, String name, String url, String username,
                               String passwordMasked, Instant updatedAt) {
    }

    @GetMapping
    public List<RegistryView> list() {
        return registryRepository.findAll().stream().map(this::toView).toList();
    }

    @PostMapping
    public RegistryView create(@Valid @RequestBody RegistryRequest request) {
        if (request.password() == null || request.password().isBlank()) {
            throw new IllegalArgumentException("新增镜像仓库必须填写密码");
        }
        RegistryConfig config = new RegistryConfig();
        apply(config, request, true);
        Instant now = Instant.now();
        config.setCreatedAt(now);
        config.setUpdatedAt(now);
        return toView(registryRepository.save(config));
    }

    @PutMapping("/{id}")
    public RegistryView update(@PathVariable Long id, @Valid @RequestBody RegistryRequest request) {
        RegistryConfig config = registryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("镜像仓库配置不存在"));
        apply(config, request, false);
        config.setUpdatedAt(Instant.now());
        return toView(registryRepository.save(config));
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        if (projectRepository.existsByRegistryConfigId(id)) {
            throw new IllegalStateException("该镜像仓库仍被发布项目使用，请先删除相关项目");
        }
        registryRepository.deleteById(id);
        return Map.of("message", "已删除");
    }

    private void apply(RegistryConfig config, RegistryRequest request, boolean requirePassword) {
        config.setName(request.name().trim());
        config.setUrl(normalizeUrl(request.url()));
        config.setUsername(request.username().trim());
        if (request.password() != null && !request.password().isBlank()) {
            config.setPassword(request.password());
        } else if (requirePassword) {
            throw new IllegalArgumentException("新增镜像仓库必须填写密码");
        }
    }

    /**
     * 镜像引用不能带协议；统一为 host[:port][/path] 形式，并去掉末尾斜杠。
     */
    private String normalizeUrl(String raw) {
        String url = raw == null ? "" : raw.trim().replaceAll("^https?://", "").replaceAll("/+$", "");
        if (url.isBlank() || url.contains("://")) {
            throw new IllegalArgumentException("镜像仓库地址格式应为 host:port 或 host:port/仓库路径，不要带 http://");
        }
        return url;
    }

    private RegistryView toView(RegistryConfig config) {
        return new RegistryView(config.getId(), config.getName(), config.getUrl(),
                config.getUsername(), "******", config.getUpdatedAt());
    }
}
