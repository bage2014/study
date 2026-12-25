package com.example.cidi.release.deploy;

import com.example.cidi.release.build.Images;
import com.example.cidi.release.config.ReleaseConfig;
import com.example.cidi.release.project.ReleaseEnv;
import com.example.cidi.release.project.ReleaseEnvRepository;
import com.example.cidi.release.project.ReleaseProject;
import com.example.cidi.release.project.ReleaseRecord;
import com.example.cidi.release.project.ReleaseRecordRepository;
import com.example.cidi.release.task.CommandRunner;
import com.example.cidi.release.task.TaskLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * 部署编排：每个发布项目一套独立 compose 栈（blue/green + nginx），
 * 全部动作由页面触发，不再需要人工执行脚本。
 */
@Service
public class DeployService {

    private static final Logger log = LoggerFactory.getLogger(DeployService.class);

    private final ReleaseConfig config;
    private final CommandRunner commandRunner;
    private final TemplateService templateService;
    private final SmokeService smokeService;
    private final ReleaseEnvRepository envRepository;
    private final ReleaseRecordRepository recordRepository;

    public DeployService(ReleaseConfig config,
                         CommandRunner commandRunner,
                         TemplateService templateService,
                         SmokeService smokeService,
                         ReleaseEnvRepository envRepository,
                         ReleaseRecordRepository recordRepository) {
        this.config = config;
        this.commandRunner = commandRunner;
        this.templateService = templateService;
        this.smokeService = smokeService;
        this.envRepository = envRepository;
        this.recordRepository = recordRepository;
    }

    public void deploy(ReleaseProject project, String tag, boolean canary, String operator, TaskLog log) {
        String image = Images.ref(project, tag);
        log.section("发布 " + project.getName() + " 版本 " + tag + (canary ? "（灰度模式）" : "（全量切换）"));
        if (!imageExists(image)) {
            throw new IllegalStateException("镜像不存在：" + image + "，请先执行“打包”");
        }
        ReleaseEnv env = envRepository.findByProjectId(project.getId()).orElse(null);
        if (env == null || !Files.exists(composeFile(project))) {
            bootstrap(project, tag, operator, log);
            return;
        }

        String active = env.getActiveSlot();
        String target = otherSlot(active);
        String prevTag = tagOf(env, target);
        ReleaseRecord record = startRecord(project, tag, target, prevTag, operator);
        try {
            setTag(env, target, tag);
            env.setUpdatedAt(Instant.now());
            envRepository.save(env);
            renderStatic(project);
            renderCompose(project, env);

            log.section("启动 " + target + " 槽，镜像 " + image);
            composeRun(project, log, "up", "-d", "--no-deps", "app-" + target);
            if (!waitHealthy(project, "app-" + target, 180, log)) {
                composeRun(project, log, "stop", "app-" + target);
                if (prevTag != null) {
                    setTag(env, target, prevTag);
                    envRepository.save(env);
                    renderCompose(project, env);
                }
                throw new IllegalStateException("新版本未就绪，已停止 " + target + " 槽，流量仍保持在 " + active);
            }

            if (canary) {
                env.setCanaryPct(0);
                envRepository.save(env);
                writeCanary(project, env, 0);
                reloadNginx(project, log);
                log.line("已部署到 " + target + " 槽，当前 0% 流量，请继续设置灰度比例");
            } else {
                env.setActiveSlot(target);
                env.setCanaryPct(0);
                envRepository.save(env);
                writeCanary(project, env, 0);
                reloadNginx(project, log);
                log.line("流量已切到 " + target + " 槽（" + tag + "）");
                try {
                    smokeWithRetry(project, log);
                } catch (RuntimeException e) {
                    env.setActiveSlot(active);
                    env.setCanaryPct(0);
                    envRepository.save(env);
                    writeCanary(project, env, 0);
                    reloadNginx(project, log);
                    throw new IllegalStateException("冒烟未通过，已自动退回 " + active + " 槽：" + e.getMessage());
                }
            }
            finishRecord(record, "SUCCESS", "发布成功");
            log.section("发布完成");
        } catch (RuntimeException e) {
            finishRecord(record, "FAILED", e.getMessage());
            throw e;
        }
    }

    /**
     * 首次发布：blue/green 使用同一镜像，先把 nginx 与两个槽拉起来，
     * 之后所有发布都只动非活跃槽。
     */
    private void bootstrap(ReleaseProject project, String tag, String operator, TaskLog log) {
        ReleaseEnv env = envRepository.findByProjectId(project.getId()).orElseGet(ReleaseEnv::new);
        env.setProjectId(project.getId());
        env.setActiveSlot("blue");
        env.setTagBlue(tag);
        env.setTagGreen(tag);
        env.setCanaryPct(0);
        env.setUpdatedAt(Instant.now());
        envRepository.save(env);

        ReleaseRecord record = startRecord(project, tag, "blue", null, operator);
        try {
            log.section("首次初始化运行栈：blue / green 均为 " + tag);
            renderStatic(project);
            writeCanary(project, env, 0);
            renderCompose(project, env);
            composeRun(project, log, "up", "-d");
            boolean blue = waitHealthy(project, "app-blue", 180, log);
            boolean green = waitHealthy(project, "app-green", 180, log);
            boolean nginx = waitHealthy(project, "nginx", 60, log);
            if (!blue || !green || !nginx) {
                throw new IllegalStateException("首次启动未全部就绪，请查看容器日志");
            }
            finishRecord(record, "SUCCESS", "首次发布成功");
            log.line("访问入口：http://" + config.getHostAddress() + ":" + project.getEdgePort());
        } catch (RuntimeException e) {
            finishRecord(record, "FAILED", e.getMessage());
            throw e;
        }
    }

    public void canary(ReleaseProject project, Integer pct, TaskLog log) {
        if (pct == null || pct < 0 || pct > 100) {
            throw new IllegalArgumentException("灰度比例必须是 0-100 的整数");
        }
        ReleaseEnv env = requireEnv(project);
        String active = env.getActiveSlot();
        String target = otherSlot(active);
        log.section("调整灰度比例至 " + pct + "%");
        if (containerId(project, "app-" + target).isBlank()) {
            throw new IllegalStateException("目标槽 app-" + target
                    + " 未运行，请先用“灰度发布”部署新版本");
        }
        writeCanary(project, env, pct);
        reloadNginx(project, log);
        env.setCanaryPct(pct);
        env.setUpdatedAt(Instant.now());
        envRepository.save(env);
        log.line(pct + "% 流量进入 app-" + target + "，其余进入 app-" + active);
        if (pct == 100) {
            log.line("提示：确认无异常后执行“固化”，把稳定槽切到 " + target);
        }
    }

    public void switchSlot(ReleaseProject project, String slotOption, String operator, TaskLog log) {
        ReleaseEnv env = requireEnv(project);
        String active = env.getActiveSlot();
        String slot = slotOption == null || slotOption.isBlank() ? otherSlot(active) : slotOption.trim();
        if (!slot.matches("blue|green")) {
            throw new IllegalArgumentException("槽位只能是 blue 或 green");
        }
        if (slot.equals(active)) {
            writeCanary(project, env, 0);
            reloadNginx(project, log);
            env.setCanaryPct(0);
            env.setUpdatedAt(Instant.now());
            envRepository.save(env);
            log.line(slot + " 已是稳定槽，仅清空灰度配置");
            return;
        }
        if (!waitHealthy(project, "app-" + slot, 60, log)) {
            throw new IllegalStateException(slot + " 槽未就绪，拒绝固化");
        }
        String slotTag = tagOf(env, slot);
        if (slotTag == null) {
            throw new IllegalStateException(slot + " 槽没有可用的镜像版本");
        }
        String prevTag = tagOf(env, active);
        log.section("固化稳定槽 " + active + " -> " + slot + "（" + slotTag + "）");
        env.setActiveSlot(slot);
        env.setCanaryPct(0);
        env.setUpdatedAt(Instant.now());
        envRepository.save(env);
        writeCanary(project, env, 0);
        reloadNginx(project, log);
        ReleaseRecord record = startRecord(project, slotTag, slot, prevTag, operator);
        finishRecord(record, "SUCCESS", "固化完成");
        log.line("稳定槽已切到 " + slot);
    }

    public void rollback(ReleaseProject project, String tagOption, String operator, TaskLog log) {
        ReleaseEnv env = requireEnv(project);
        String active = env.getActiveSlot();
        String current = tagOf(env, active);
        String tag = tagOption == null || tagOption.isBlank()
                ? previousTag(project, active, current)
                : tagOption.trim();
        log.section("回滚 " + current + " -> " + tag);
        deploy(project, tag, false, operator, log);
    }

    public void smoke(ReleaseProject project, TaskLog log) {
        log.section("冒烟检查 " + smokeService.url(project));
        smokeService.check(project);
        log.line("冒烟通过");
    }

    /**
     * 槽位容器重建后 Docker DNS 可能短暂保留旧 IP，给 Nginx 留出重新解析的时间再判定失败。
     */
    private void smokeWithRetry(ReleaseProject project, TaskLog log) {
        RuntimeException last = null;
        for (int attempt = 1; attempt <= 8; attempt++) {
            try {
                smoke(project, log);
                return;
            } catch (RuntimeException e) {
                last = e;
                if (attempt < 8) {
                    log.line("冒烟暂未通过（" + attempt + "/8），等待 Nginx 上游刷新：" + e.getMessage());
                    try {
                        Thread.sleep(2000L);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new IllegalStateException("冒烟等待被中断", ie);
                    }
                }
            }
        }
        throw last == null ? new IllegalStateException("冒烟失败") : last;
    }

    /**
     * 删除项目时尽力清理运行栈，失败不影响数据库清理。
     */
    public void destroy(ReleaseProject project) {
        try {
            if (Files.exists(composeFile(project))) {
                commandRunner.capture(composeCommand(project, "down", "--remove-orphans"), stackDir(project));
            }
            deleteRecursively(stackDir(project));
        } catch (Exception e) {
            log.warn("清理项目运行栈失败：{}", e.getMessage());
        }
    }

    private ReleaseEnv requireEnv(ReleaseProject project) {
        return envRepository.findByProjectId(project.getId())
                .orElseThrow(() -> new IllegalStateException("项目尚未初始化，请先执行一次“发布”"));
    }

    private String previousTag(ReleaseProject project, String active, String current) {
        List<ReleaseRecord> records = recordRepository.findByProjectIdOrderByIdDesc(project.getId());
        for (ReleaseRecord record : records) {
            if ("SUCCESS".equals(record.getStatus()) && active.equals(record.getSlot())
                    && Objects.equals(current, record.getTag()) && record.getPrevTag() != null) {
                return record.getPrevTag();
            }
        }
        for (ReleaseRecord record : records) {
            if ("SUCCESS".equals(record.getStatus()) && active.equals(record.getSlot())
                    && !Objects.equals(current, record.getTag()) && record.getTag() != null) {
                return record.getTag();
            }
        }
        throw new IllegalStateException("没有可回滚的历史版本");
    }

    private ReleaseRecord startRecord(ReleaseProject project, String tag, String slot,
                                      String prevTag, String operator) {
        ReleaseRecord record = new ReleaseRecord();
        record.setProjectId(project.getId());
        record.setTag(tag);
        record.setSlot(slot);
        record.setPrevTag(prevTag);
        record.setStatus("RUNNING");
        record.setOperator(operator == null ? "unknown" : operator);
        record.setCreatedAt(Instant.now());
        return recordRepository.save(record);
    }

    private void finishRecord(ReleaseRecord record, String status, String message) {
        if (!"RUNNING".equals(record.getStatus())) {
            return;
        }
        record.setStatus(status);
        record.setMessage(truncate(message));
        record.setFinishedAt(Instant.now());
        recordRepository.save(record);
    }

    private void renderStatic(ReleaseProject project) {
        Path confDir = stackDir(project).resolve("nginx/conf.d");
        try {
            Files.createDirectories(confDir);
            Files.writeString(confDir.resolve("00-upstream.conf"),
                    templateService.render("nginx/00-upstream.conf.tpl", Map.of()), StandardCharsets.UTF_8);
            Files.writeString(confDir.resolve("20-server.conf"),
                    templateService.render("nginx/20-server.conf.tpl", Map.of()), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("生成 Nginx 配置失败：" + e.getMessage(), e);
        }
    }

    private void renderCompose(ReleaseProject project, ReleaseEnv env) {
        Path dir = stackDir(project);
        try {
            Files.createDirectories(dir.resolve("nginx/conf.d"));
            String content = templateService.render("app-stack.compose.yml.tpl", Map.of(
                    "IMAGE_BLUE", Images.ref(project, nullToEmpty(env.getTagBlue())),
                    "IMAGE_GREEN", Images.ref(project, nullToEmpty(env.getTagGreen())),
                    "TAG_BLUE", nullToEmpty(env.getTagBlue()),
                    "TAG_GREEN", nullToEmpty(env.getTagGreen()),
                    "ENV", project.getEnvName(),
                    "EDGE_PORT", String.valueOf(project.getEdgePort()),
                    "SMOKE_PATH", smokePath(project),
                    "HOST_STACK_DIR", hostStackDir(project)));
            Files.writeString(composeFile(project), content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("生成 compose 文件失败：" + e.getMessage(), e);
        }
    }

    private void writeCanary(ReleaseProject project, ReleaseEnv env, int pct) {
        String stable = env.getActiveSlot();
        String canarySlot = otherSlot(stable);
        String content = pct <= 0
                ? templateService.render("nginx/10-canary-zero.conf.tpl", Map.of("STABLE", stable))
                : templateService.render("nginx/10-canary-split.conf.tpl", Map.of(
                        "PCT", String.valueOf(pct),
                        "STABLE", stable,
                        "CANARY", canarySlot));
        try {
            Path file = stackDir(project).resolve("nginx/conf.d/10-canary.conf");
            Files.createDirectories(file.getParent());
            Files.writeString(file, content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("写入灰度配置失败：" + e.getMessage(), e);
        }
    }

    private void reloadNginx(ReleaseProject project, TaskLog log) {
        if (containerId(project, "nginx").isBlank()) {
            log.line("Nginx 未运行，配置已写入，待启动后生效");
            return;
        }
        composeRun(project, log, "exec", "-T", "nginx", "nginx", "-t");
        composeRun(project, log, "exec", "-T", "nginx", "nginx", "-s", "reload");
        log.line("Nginx 已重载");
    }

    private boolean waitHealthy(ReleaseProject project, String service, int timeoutSeconds, TaskLog log) {
        long deadline = System.currentTimeMillis() + timeoutSeconds * 1000L;
        String lastStatus = "";
        while (System.currentTimeMillis() < deadline) {
            String containerId = containerId(project, service);
            if (!containerId.isBlank()) {
                String status = commandRunner.capture(List.of("docker", "inspect", "-f",
                        "{{if .State.Health}}{{.State.Health.Status}}{{else}}{{.State.Status}}{{end}}",
                        containerId), null).trim();
                if ("healthy".equals(status) || "running".equals(status)) {
                    log.line(service + " 就绪（" + status + "）");
                    return true;
                }
                if (!status.equals(lastStatus)) {
                    log.line("等待 " + service + " 就绪，当前状态：" + status);
                    lastStatus = status;
                }
            }
            try {
                Thread.sleep(3000L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        log.line(service + " 健康检查超时（" + timeoutSeconds + " 秒）");
        return false;
    }

    private boolean imageExists(String image) {
        return !commandRunner.capture(List.of("docker", "image", "inspect",
                "--format", "{{.Id}}", image), null).isBlank();
    }

    private String containerId(ReleaseProject project, String service) {
        return commandRunner.capture(composeCommand(project, "ps", "-q", service), stackDir(project)).trim();
    }

    private void composeRun(ReleaseProject project, TaskLog log, String... args) {
        try {
            commandRunner.runOrFail(composeCommand(project, args), stackDir(project), log);
        } catch (IOException e) {
            throw new IllegalStateException("执行 docker compose 失败：" + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("执行 docker compose 被中断");
        }
    }

    private List<String> composeCommand(ReleaseProject project, String... args) {
        List<String> command = new ArrayList<>(List.of(
                "docker", "compose",
                "-p", stackName(project),
                "-f", composeFile(project).toString()));
        command.addAll(Arrays.asList(args));
        return command;
    }

    /**
     * 容器健康检查与发布后冒烟共用该路径；为空时只检查根路径。
     */
    private String smokePath(ReleaseProject project) {
        String path = project.getSmokePath();
        if (path == null || path.isBlank()) {
            return "/";
        }
        return path.startsWith("/") ? path : "/" + path;
    }

    /**
     * 宿主机视角的栈目录：Windows/macOS 下与容器内路径不同，需要单独换算。
     */
    private String hostStackDir(ReleaseProject project) {
        String host = config.getHostDataDir() == null || config.getHostDataDir().isBlank()
                ? config.getDataDir() : config.getHostDataDir();
        String base = host.replace('\\', '/');
        boolean absolute = base.startsWith("/")
                || (base.length() > 2 && base.charAt(1) == ':' && base.charAt(2) == '/');
        if (!absolute) {
            base = Path.of(host).toAbsolutePath().normalize().toString().replace('\\', '/');
        }
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base + "/stacks/p" + project.getId();
    }

    private Path stackDir(ReleaseProject project) {
        return Path.of(config.getStackRoot()).toAbsolutePath().normalize().resolve("p" + project.getId());
    }

    private Path composeFile(ReleaseProject project) {
        return stackDir(project).resolve("docker-compose.yml");
    }

    private String stackName(ReleaseProject project) {
        return "cidi-p" + project.getId();
    }

    private String otherSlot(String slot) {
        return "blue".equals(slot) ? "green" : "blue";
    }

    private String tagOf(ReleaseEnv env, String slot) {
        return "blue".equals(slot) ? env.getTagBlue() : env.getTagGreen();
    }

    private void setTag(ReleaseEnv env, String slot, String tag) {
        if ("blue".equals(slot)) {
            env.setTagBlue(tag);
        } else {
            env.setTagGreen(tag);
        }
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private String truncate(String message) {
        if (message == null) {
            return null;
        }
        return message.length() > 490 ? message.substring(0, 490) : message;
    }

    private void deleteRecursively(Path path) throws IOException {
        if (!Files.exists(path)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(path)) {
            for (Path item : walk.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(item);
            }
        }
    }
}
