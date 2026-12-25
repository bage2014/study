package com.example.cidi.release.gitlab;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/gitlab-configs")
public class GitlabConfigController {

    private final GitlabConfigRepository configRepository;
    private final ReleaseProjectRepository projectRepository;
    private final GitlabClient gitlabClient;

    public GitlabConfigController(GitlabConfigRepository configRepository,
                                  ReleaseProjectRepository projectRepository,
                                  GitlabClient gitlabClient) {
        this.configRepository = configRepository;
        this.projectRepository = projectRepository;
        this.gitlabClient = gitlabClient;
    }

    public record ConfigRequest(@NotBlank String name,
                                @NotBlank String baseUrl,
                                String token) {
    }

    public record ConfigView(Long id, String name, String baseUrl, String tokenMasked, Instant updatedAt) {
    }

    @GetMapping
    public List<ConfigView> list() {
        return configRepository.findAll().stream().map(this::toView).toList();
    }

    @PostMapping
    public ConfigView create(@Valid @RequestBody ConfigRequest request) {
        if (request.token() == null || request.token().isBlank()) {
            throw new IllegalArgumentException("新增配置必须填写访问令牌");
        }
        GitlabConfig config = new GitlabConfig();
        config.setName(request.name().trim());
        config.setBaseUrl(request.baseUrl().trim());
        config.setToken(request.token().trim());
        Instant now = Instant.now();
        config.setCreatedAt(now);
        config.setUpdatedAt(now);
        verify(config);
        return toView(configRepository.save(config));
    }

    @PutMapping("/{id}")
    public ConfigView update(@PathVariable Long id, @Valid @RequestBody ConfigRequest request) {
        GitlabConfig config = configRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("GitLab 配置不存在"));
        config.setName(request.name().trim());
        config.setBaseUrl(request.baseUrl().trim());
        if (request.token() != null && !request.token().isBlank()) {
            config.setToken(request.token().trim());
        }
        config.setUpdatedAt(Instant.now());
        verify(config);
        return toView(configRepository.save(config));
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        if (projectRepository.existsByGitlabConfigId(id)) {
            throw new IllegalStateException("该配置仍被发布项目使用，请先删除相关项目");
        }
        configRepository.deleteById(id);
        return Map.of("message", "已删除");
    }

    @GetMapping("/{id}/projects")
    public List<GitlabProjectDto> remoteProjects(@PathVariable Long id,
                                                 @RequestParam(required = false) String search) {
        GitlabConfig config = configRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("GitLab 配置不存在"));
        try {
            return gitlabClient.listProjects(config, search);
        } catch (Exception e) {
            throw new IllegalStateException(GitlabClient.friendlyError(e));
        }
    }

    private void verify(GitlabConfig config) {
        try {
            gitlabClient.currentUser(config);
        } catch (Exception e) {
            throw new IllegalArgumentException(GitlabClient.friendlyError(e));
        }
    }

    private ConfigView toView(GitlabConfig config) {
        String token = config.getToken();
        String masked = token == null || token.length() <= 4
                ? "****"
                : token.substring(0, 4) + "****" + token.substring(token.length() - 2);
        return new ConfigView(config.getId(), config.getName(), config.getBaseUrl(), masked, config.getUpdatedAt());
    }
}
