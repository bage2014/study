package com.example.cidi.release.task;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    public record TaskRequest(String type, String ref, String tag, Integer pct, String slot, Boolean canary) {
    }

    public record TaskView(Long id, Long projectId, String projectName, String type, String status,
                           String ref, String tag, Integer pct, String slot, Boolean canaryMode,
                           Integer exitCode, String message, String operator,
                           Instant createdAt, Instant startedAt, Instant finishedAt) {
    }

    @PostMapping("/projects/{projectId}/tasks")
    public TaskView submit(@PathVariable Long projectId,
                           @RequestBody TaskRequest request,
                           HttpSession session) {
        TaskType type;
        try {
            type = TaskType.valueOf(request.type() == null ? "" : request.type().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("未知任务类型：" + request.type());
        }
        TaskService.TaskCommand command = new TaskService.TaskCommand(
                type, request.ref(), request.tag(), request.pct(), request.slot(), request.canary());
        String operator = String.valueOf(session.getAttribute("username"));
        return toView(taskService.submit(projectId, command, operator));
    }

    @GetMapping("/tasks")
    public List<TaskView> list(@RequestParam(required = false) Long projectId) {
        return taskService.list(projectId).stream().map(this::toView).toList();
    }

    @GetMapping("/tasks/{id}")
    public TaskView get(@PathVariable Long id) {
        return toView(taskService.get(id));
    }

    @GetMapping("/tasks/{id}/log")
    public TaskService.LogChunk log(@PathVariable Long id, @RequestParam(defaultValue = "0") long offset) {
        return taskService.readLog(taskService.get(id), offset);
    }

    private TaskView toView(ReleaseTask task) {
        return new TaskView(task.getId(), task.getProjectId(), task.getProjectName(),
                task.getType().name(), task.getStatus().name(), task.getRef(), task.getTag(),
                task.getPct(), task.getSlot(), task.getCanaryMode(), task.getExitCode(),
                task.getMessage(), task.getOperator(), task.getCreatedAt(),
                task.getStartedAt(), task.getFinishedAt());
    }
}
