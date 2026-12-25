package com.example.cidi.release.project;

import com.example.cidi.release.deploy.DeployService;
import com.example.cidi.release.registry.RegistryConfig;
import com.example.cidi.release.registry.RegistryConfigRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final ReleaseEnvRepository envRepository;
    private final ReleaseRecordRepository recordRepository;
    private final DeployService deployService;
    private final RegistryConfigRepository registryConfigRepository;

    public ProjectController(ProjectService projectService,
                             ReleaseEnvRepository envRepository,
                             ReleaseRecordRepository recordRepository,
                             DeployService deployService,
                             RegistryConfigRepository registryConfigRepository) {
        this.projectService = projectService;
        this.envRepository = envRepository;
        this.recordRepository = recordRepository;
        this.deployService = deployService;
        this.registryConfigRepository = registryConfigRepository;
    }

    public record ProjectRequest(@NotBlank String name,
                                 @NotNull Long gitlabConfigId,
                                 Long gitlabProjectId,
                                 @NotBlank String projectPath,
                                 @NotBlank String repoUrl,
                                 String defaultBranch,
                                 String buildDir,
                                 String dockerfile,
                                 String registry,
                                 Long registryConfigId,
                                 @NotBlank String imageName,
                                 String envName,
                                 @NotNull Integer edgePort,
                                 Boolean pushImage,
                                 String smokePath) {
    }

    public record ProjectView(Long id, String name, Long gitlabConfigId, Long gitlabProjectId,
                              String projectPath, String repoUrl, String defaultBranch, String buildDir,
                              String dockerfile, String registry, Long registryConfigId, String imageName, String envName,
                              Integer edgePort, boolean pushImage, String smokePath,
                              String image, String activeSlot, String tagBlue, String tagGreen,
                              Integer canaryPct, Instant updatedAt) {
    }

    public record ReleaseView(Long id, String tag, String slot, String prevTag, String status,
                              String operator, String message, Instant createdAt, Instant finishedAt) {
    }

    @GetMapping
    public List<ProjectView> list() {
        return projectService.list().stream().map(this::toView).toList();
    }

    @GetMapping("/{id}")
    public ProjectView get(@PathVariable Long id) {
        return toView(projectService.get(id));
    }

    @PostMapping
    public ProjectView create(@Valid @RequestBody ProjectRequest request) {
        return toView(projectService.create(toEntity(request, new ReleaseProject())));
    }

    @PutMapping("/{id}")
    public ProjectView update(@PathVariable Long id, @Valid @RequestBody ProjectRequest request) {
        ReleaseProject patch = toEntity(request, new ReleaseProject());
        return toView(projectService.update(id, patch));
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        ReleaseProject project = projectService.get(id);
        deployService.destroy(project);
        projectService.deleteData(id);
        return Map.of("message", "已删除项目及其运行栈");
    }

    @GetMapping("/{id}/releases")
    public List<ReleaseView> releases(@PathVariable Long id) {
        projectService.get(id);
        return recordRepository.findByProjectIdOrderByIdDesc(id).stream()
                .limit(50)
                .map(r -> new ReleaseView(r.getId(), r.getTag(), r.getSlot(), r.getPrevTag(), r.getStatus(),
                        r.getOperator(), r.getMessage(), r.getCreatedAt(), r.getFinishedAt()))
                .toList();
    }

    private ReleaseProject toEntity(ProjectRequest request, ReleaseProject project) {
        project.setName(request.name());
        project.setGitlabConfigId(request.gitlabConfigId());
        project.setGitlabProjectId(request.gitlabProjectId());
        project.setProjectPath(request.projectPath());
        project.setRepoUrl(request.repoUrl());
        project.setDefaultBranch(request.defaultBranch());
        project.setBuildDir(request.buildDir());
        project.setDockerfile(request.dockerfile());
        project.setRegistryConfigId(request.registryConfigId());
        if (request.registryConfigId() == null) {
            project.setRegistry(request.registry());
        } else {
            RegistryConfig registryConfig = registryConfigRepository.findById(request.registryConfigId())
                    .orElseThrow(() -> new IllegalArgumentException("镜像仓库配置不存在"));
            project.setRegistry(registryConfig.getUrl());
        }
        project.setImageName(request.imageName());
        project.setEnvName(request.envName());
        project.setEdgePort(request.edgePort());
        project.setPushImage(Boolean.TRUE.equals(request.pushImage()));
        project.setSmokePath(request.smokePath());
        return project;
    }

    private ProjectView toView(ReleaseProject project) {
        ReleaseEnv env = envRepository.findByProjectId(project.getId()).orElse(null);
        String registry = project.getRegistry() == null || project.getRegistry().isBlank()
                ? ""
                : project.getRegistry() + "/";
        return new ProjectView(project.getId(), project.getName(), project.getGitlabConfigId(),
                project.getGitlabProjectId(), project.getProjectPath(), project.getRepoUrl(),
                project.getDefaultBranch(), project.getBuildDir(), project.getDockerfile(),
                project.getRegistry(), project.getRegistryConfigId(), project.getImageName(), project.getEnvName(),
                project.getEdgePort(), project.isPushImage(), project.getSmokePath(),
                registry + project.getImageName(),
                env == null ? "未初始化" : env.getActiveSlot(),
                env == null ? null : env.getTagBlue(),
                env == null ? null : env.getTagGreen(),
                env == null ? 0 : env.getCanaryPct(),
                project.getUpdatedAt());
    }
}
