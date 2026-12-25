package com.example.cidi.release.task;

import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 统一的外部命令执行入口：输出逐行写入任务日志，敏感串自动打码。
 */
@Component
public class CommandRunner {

    public int run(List<String> command, Path workDir, TaskLog log, String... secrets)
            throws IOException, InterruptedException {
        return execute(command, workDir, log, null, secrets);
    }

    /**
     * 向命令标准输入写入内容（如 docker login --password-stdin），避免密码出现在命令行参数中。
     */
    public int runWithInput(List<String> command, Path workDir, TaskLog log, String input, String... secrets)
            throws IOException, InterruptedException {
        return execute(command, workDir, log, input, secrets);
    }

    public int runWithInputOrFail(List<String> command, Path workDir, TaskLog log, String input, String... secrets)
            throws IOException, InterruptedException {
        int exit = runWithInput(command, workDir, log, input, secrets);
        if (exit != 0) {
            throw new CommandFailedException("命令执行失败（exit " + exit + "）：" + command.get(0), exit);
        }
        return exit;
    }

    private int execute(List<String> command, Path workDir, TaskLog log, String input, String... secrets)
            throws IOException, InterruptedException {
        log.line("$ " + redact(String.join(" ", command), secrets));
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);
        if (workDir != null) {
            builder.directory(workDir.toFile());
        }
        Process process = builder.start();
        if (input != null) {
            try (OutputStream stdin = process.getOutputStream()) {
                stdin.write(input.getBytes(StandardCharsets.UTF_8));
                stdin.flush();
            }
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                log.line(redact(line, secrets));
            }
        }
        int exit = process.waitFor();
        log.line("[exit " + exit + "]");
        return exit;
    }

    public int runOrFail(List<String> command, Path workDir, TaskLog log, String... secrets)
            throws IOException, InterruptedException {
        int exit = run(command, workDir, log, secrets);
        if (exit != 0) {
            throw new CommandFailedException("命令执行失败（exit " + exit + "）：" + command.get(0), exit);
        }
        return exit;
    }

    /**
     * 只取标准输出，用于查询容器状态这类不需要进任务的命令。
     */
    public String capture(List<String> command, Path workDir) {
        try {
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectError(ProcessBuilder.Redirect.DISCARD);
            if (workDir != null) {
                builder.directory(workDir.toFile());
            }
            Process process = builder.start();
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append('\n');
                }
            }
            if (!process.waitFor(30, TimeUnit.SECONDS)) {
                process.destroyForcibly();
            }
            return output.toString().trim();
        } catch (Exception e) {
            return "";
        }
    }

    private String redact(String text, String... secrets) {
        String result = text;
        for (String secret : secrets) {
            if (secret != null && !secret.isBlank()) {
                result = result.replace(secret, "***");
            }
        }
        return result;
    }
}
