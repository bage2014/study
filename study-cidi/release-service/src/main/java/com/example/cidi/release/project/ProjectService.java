package com.example.cidi.release.project;

import com.example.cidi.release.task.ReleaseTaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ProjectService {

    private final ReleaseProjectRepository projectRepository;
    private final ReleaseEnvRepository envRepository;
    private final ReleaseRecordRepository recordRepository;
    private final ReleaseTaskRepository taskRepository;

    public ProjectService(ReleaseProjectRepository projectRepository,
                          ReleaseEnvRepository envRepository,
                          ReleaseRecordRepository recordRepository,
                          ReleaseTaskRepository taskRepository) {
        this.projectRepository = projectRepository;
        this.envRepository = envRepository;
        this.recordRepository = recordRepository;
        this.taskRepository = taskRepository;
    }

    public List<ReleaseProject> list() {
        return projectRepository.findAll();
    }

    public ReleaseProject get(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("发布项目不存在"));
    }

    public ReleaseProject create(ReleaseProject project) {
        if (projectRepository.existsByName(project.getName())) {
            throw new IllegalArgumentException("项目名称已存在：" + project.getName());
        }
        normalize(project);
        project.setCreatedAt(Instant.now());
        project.setUpdatedAt(Instant.now());
        return projectRepository.save(project);
    }

    public ReleaseProject update(Long id, ReleaseProject patch) {
        ReleaseProject project = get(id);
        if (!project.getName().equals(patch.getName()) && projectRepository.existsByName(patch.getName())) {
            throw new IllegalArgumentException("项目名称已存在：" + patch.getName());
        }
        project.setName(patch.getName());
        project.setGitlabConfigId(patch.getGitlabConfigId());
        project.setGitlabProjectId(patch.getGitlabProjectId());
        project.setProjectPath(patch.getProjectPath());
        project.setRepoUrl(patch.getRepoUrl());
        project.setDefaultBranch(patch.getDefaultBranch());
        project.setBuildDir(patch.getBuildDir());
        project.setDockerfile(patch.getDockerfile());
        project.setRegistry(patch.getRegistry());
        project.setRegistryConfigId(patch.getRegistryConfigId());
        project.setImageName(patch.getImageName());
        project.setEnvName(patch.getEnvName());
        project.setEdgePort(patch.getEdgePort());
        project.setPushImage(patch.isPushImage());
        project.setSmokePath(patch.getSmokePath());
        normalize(project);
        if (projectRepository.existsByEdgePortAndIdNot(project.getEdgePort(), id)) {
            throw new IllegalArgumentException("对外端口已被其他项目占用：" + project.getEdgePort());
        }
        project.setUpdatedAt(Instant.now());
        return projectRepository.save(project);
    }

    @Transactional
    public void deleteData(Long projectId) {
        recordRepository.deleteByProjectId(projectId);
        envRepository.deleteByProjectId(projectId);
        taskRepository.deleteByProjectId(projectId);
        projectRepository.deleteById(projectId);
    }

    private void normalize(ReleaseProject project) {
        project.setName(trim(project.getName()));
        project.setProjectPath(trim(project.getProjectPath()));
        project.setRepoUrl(trim(project.getRepoUrl()));
        project.setDefaultBranch(blankTo(project.getDefaultBranch(), "main"));
        project.setDockerfile(blankTo(project.getDockerfile(), "Dockerfile"));
        project.setImageName(trim(project.getImageName()));
        project.setEnvName(blankTo(project.getEnvName(), "prod"));
        project.setSmokePath(blankTo(project.getSmokePath(), "/api/version"));

        String buildDir = blankTo(project.getBuildDir(), ".");
        buildDir = buildDir.replace('\\', '/').replaceAll("^/+", "").replaceAll("/+$", "");
        project.setBuildDir(buildDir.isBlank() ? "." : buildDir);

        String registry = project.getRegistry();
        if (registry != null) {
            registry = registry.trim().replaceAll("/+$", "");
            project.setRegistry(registry.isBlank() ? null : registry);
        }

        if (project.getEdgePort() == null || project.getEdgePort() < 1 || project.getEdgePort() > 65535) {
            throw new IllegalArgumentException("对外端口必须在 1-65535 之间");
        }
        if (!project.getImageName().matches("[a-z0-9][a-z0-9._/-]*")) {
            throw new IllegalArgumentException("镜像名只能使用小写字母、数字、点、下划线、斜杠和横线");
        }
        if (project.getSmokePath().startsWith("/") == false) {
            project.setSmokePath("/" + project.getSmokePath());
        }
    }

    private String blankTo(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
