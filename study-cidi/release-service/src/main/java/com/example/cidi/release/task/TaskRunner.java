package com.example.cidi.release.task;

import com.example.cidi.release.build.BuildService;
import com.example.cidi.release.config.ReleaseConfig;
import com.example.cidi.release.deploy.DeployService;
import com.example.cidi.release.project.ProjectService;
import com.example.cidi.release.project.ReleaseProject;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.time.Instant;

@Component
public class TaskRunner {

    private final ReleaseTaskRepository taskRepository;
    private final ProjectService projectService;
    private final BuildService buildService;
    private final DeployService deployService;
    private final ReleaseConfig config;

    public TaskRunner(ReleaseTaskRepository taskRepository,
                      ProjectService projectService,
                      BuildService buildService,
                      DeployService deployService,
                      ReleaseConfig config) {
        this.taskRepository = taskRepository;
        this.projectService = projectService;
        this.buildService = buildService;
        this.deployService = deployService;
        this.config = config;
    }

    public void run(Long taskId) {
        ReleaseTask task = taskRepository.findById(taskId).orElse(null);
        if (task == null) {
            return;
        }
        task.setStatus(TaskStatus.RUNNING);
        task.setStartedAt(Instant.now());
        taskRepository.save(task);

        Path logFile = Path.of(config.getLogRoot()).resolve("task-" + taskId + ".log");
        task.setLogFile(logFile.toString());
        taskRepository.save(task);

        String logName = task.getType().name();
        try (TaskLog log = new TaskLog(logFile)) {
            log.section("任务 #" + taskId + " " + logName + " 开始");
            ReleaseProject project = projectService.get(task.getProjectId());
            String ref = task.getRef() == null || task.getRef().isBlank()
                    ? project.getDefaultBranch()
                    : task.getRef();

            switch (task.getType()) {
                case COMPILE -> buildService.compile(project, ref, log);
                case TEST -> buildService.test(project, ref, log);
                case PACKAGE -> buildService.packageImage(project, ref, task.getTag(), log);
                case DEPLOY -> deployService.deploy(project, task.getTag(),
                        Boolean.TRUE.equals(task.getCanaryMode()), task.getOperator(), log);
                case CANARY -> deployService.canary(project, task.getPct(), log);
                case SWITCH -> deployService.switchSlot(project, task.getSlot(), task.getOperator(), log);
                case ROLLBACK -> deployService.rollback(project, task.getTag(), task.getOperator(), log);
                case SMOKE -> deployService.smoke(project, log);
            }
            task.setStatus(TaskStatus.SUCCESS);
            task.setExitCode(0);
            task.setMessage("执行成功");
            log.section("任务完成");
        } catch (Exception e) {
            String message = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            task.setStatus(TaskStatus.FAILED);
            task.setMessage(truncate(message));
            if (e instanceof CommandFailedException failed) {
                task.setExitCode(failed.getExitCode());
            }
            appendError(logFile, message);
        } finally {
            task.setFinishedAt(Instant.now());
            taskRepository.save(task);
        }
    }

    private void appendError(Path logFile, String message) {
        try (TaskLog log = new TaskLog(logFile)) {
            log.line("[ERROR] " + message);
            log.section("任务失败");
        } catch (Exception ignored) {
            // 日志写失败时只保留数据库状态
        }
    }

    private String truncate(String message) {
        return message.length() > 490 ? message.substring(0, 490) : message;
    }
}
