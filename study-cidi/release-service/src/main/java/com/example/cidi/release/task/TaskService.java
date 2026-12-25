package com.example.cidi.release.task;

import com.example.cidi.release.config.ReleaseConfig;
import com.example.cidi.release.project.ProjectService;
import com.example.cidi.release.project.ReleaseProject;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TaskService {

    private final ReleaseTaskRepository taskRepository;
    private final ProjectService projectService;
    private final TaskRunner taskRunner;
    private final ReleaseConfig config;
    private final ThreadPoolTaskExecutor executor;

    public TaskService(ReleaseTaskRepository taskRepository,
                       ProjectService projectService,
                       TaskRunner taskRunner,
                       ReleaseConfig config,
                       @Qualifier("releaseTaskExecutor") ThreadPoolTaskExecutor executor) {
        this.taskRepository = taskRepository;
        this.projectService = projectService;
        this.taskRunner = taskRunner;
        this.config = config;
        this.executor = executor;
    }

    public record TaskCommand(TaskType type, String ref, String tag, Integer pct, String slot, Boolean canary) {
    }

    public record LogChunk(long offset, String content, String status) {
    }

    public ReleaseTask submit(Long projectId, TaskCommand command, String operator) {
        ReleaseProject project = projectService.get(projectId);
        if (taskRepository.existsByProjectIdAndStatusIn(projectId,
                List.of(TaskStatus.QUEUED, TaskStatus.RUNNING))) {
            throw new IllegalStateException("该项目已有任务在执行，请等待完成后再操作");
        }
        if (command.type() == null) {
            throw new IllegalArgumentException("任务类型不能为空");
        }
        validate(command);

        ReleaseTask task = new ReleaseTask();
        task.setProjectId(projectId);
        task.setProjectName(project.getName());
        task.setType(command.type());
        task.setStatus(TaskStatus.QUEUED);
        task.setRef(blankToNull(command.ref()));
        task.setTag(blankToNull(command.tag()));
        task.setPct(command.pct());
        task.setSlot(blankToNull(command.slot()));
        task.setCanaryMode(Boolean.TRUE.equals(command.canary()));
        task.setOperator(operator == null || operator.isBlank() ? "unknown" : operator);
        task.setCreatedAt(Instant.now());
        ReleaseTask saved = taskRepository.save(task);

        executor.execute(() -> taskRunner.run(saved.getId()));
        return saved;
    }

    public List<ReleaseTask> list(Long projectId) {
        if (projectId == null) {
            return taskRepository.findTop50ByOrderByIdDesc();
        }
        return taskRepository.findTop50ByProjectIdOrderByIdDesc(projectId);
    }

    public ReleaseTask get(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("任务不存在"));
    }

    public LogChunk readLog(ReleaseTask task, long offset) {
        if (task.getLogFile() == null) {
            return new LogChunk(0, "", task.getStatus().name());
        }
        Path file = Path.of(task.getLogFile());
        if (!Files.exists(file)) {
            return new LogChunk(0, "", task.getStatus().name());
        }
        try {
            long size = Files.size(file);
            if (offset < 0 || offset > size) {
                offset = 0;
            }
            long max = 200_000;
            long length = Math.min(size - offset, max);
            if (length <= 0) {
                return new LogChunk(offset, "", task.getStatus().name());
            }
            byte[] buffer = new byte[(int) length];
            try (RandomAccessFile raf = new RandomAccessFile(file.toFile(), "r")) {
                raf.seek(offset);
                raf.readFully(buffer);
            }
            int used = buffer.length;
            if (offset + used < size) {
                // 只返回完整行，避免把多字节字符截断
                for (int i = buffer.length - 1; i >= 0; i--) {
                    if (buffer[i] == '\n') {
                        used = i + 1;
                        break;
                    }
                }
            }
            String content = new String(buffer, 0, used, StandardCharsets.UTF_8);
            return new LogChunk(offset + used, content, task.getStatus().name());
        } catch (IOException e) {
            throw new IllegalStateException("读取任务日志失败：" + e.getMessage(), e);
        }
    }

    private void validate(TaskCommand command) {
        switch (command.type()) {
            case PACKAGE, DEPLOY -> {
                if (command.tag() == null || command.tag().isBlank()) {
                    throw new IllegalArgumentException("该操作必须填写版本号（镜像 tag）");
                }
                if (!command.tag().trim().matches("[A-Za-z0-9][A-Za-z0-9._-]{0,63}")) {
                    throw new IllegalArgumentException("版本号只能使用字母、数字、点、下划线和横线");
                }
            }
            case CANARY -> {
                if (command.pct() == null || command.pct() < 0 || command.pct() > 100) {
                    throw new IllegalArgumentException("灰度比例必须是 0-100 的整数");
                }
            }
            case SWITCH -> {
                if (command.slot() != null && !command.slot().isBlank()
                        && !command.slot().matches("blue|green")) {
                    throw new IllegalArgumentException("槽位只能是 blue 或 green");
                }
            }
            default -> {
                // 其余任务无必填参数
            }
        }
        if (config.getTemplateDir() == null) {
            throw new IllegalStateException("模板目录未配置");
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
