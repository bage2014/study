package com.example.cidi.service;

import com.example.cidi.config.ShellConfig;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * 负责真正拉起外部脚本进程，并把输出回收给调用方。
 * 按所选环境决定解释器：linux/mac 走 /bin/bash，windows 走 cmd / powershell。
 */
@Service
public class ShellExecutor {

    private static final int MAX_OUTPUT_LENGTH = 20000;

    private final ShellConfig config;
    private final Charset processCharset;

    public ShellExecutor(ShellConfig config) {
        this.config = config;
        this.processCharset = resolveProcessCharset();
    }

    public ExecResult run(Path script, String platform, List<String> args) {
        List<String> command = buildCommand(script, platform, args);
        ProcessBuilder builder = new ProcessBuilder(command)
                // 工作目录设为脚本所在目录，脚本内部即可只写相对路径
                .directory(script.getParent().toFile())
                .redirectErrorStream(true);

        long startAt = System.currentTimeMillis();
        StringBuilder output = new StringBuilder();
        int exitCode;
        try {
            Process process = builder.start();
            Thread reader = new Thread(() -> collect(process.getInputStream(), output), "shell-output-reader");
            reader.setDaemon(true);
            reader.start();

            boolean finished = process.waitFor(config.getTimeoutSeconds(), TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                process.waitFor(5, TimeUnit.SECONDS);
                output.append("\n[超时] 执行超过 ").append(config.getTimeoutSeconds()).append(" 秒，已强制终止\n");
            }
            reader.join(2000);
            exitCode = finished ? process.exitValue() : -1;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("脚本执行被中断");
        } catch (Exception e) {
            throw new IllegalStateException("脚本执行失败：" + e.getMessage(), e);
        }

        return new ExecResult(String.join(" ", command), exitCode, truncate(output.toString()),
                System.currentTimeMillis() - startAt);
    }

    private List<String> buildCommand(Path script, String platform, List<String> args) {
        String fileName = script.getFileName().toString();
        String lower = fileName.toLowerCase(Locale.ROOT);
        List<String> command = new ArrayList<>();

        if ("windows".equalsIgnoreCase(platform)) {
            if (lower.endsWith(".bat") || lower.endsWith(".cmd")) {
                command.add("cmd.exe");
                command.add("/c");
            } else if (lower.endsWith(".ps1")) {
                command.add("powershell.exe");
                command.add("-NoProfile");
                command.add("-ExecutionPolicy");
                command.add("Bypass");
                command.add("-File");
            } else if (lower.endsWith(".sh")) {
                command.add("bash");
            }
        } else {
            // linux / mac
            if (lower.endsWith(".sh")) {
                command.add("/bin/bash");
            }
        }
        command.add(script.toString());
        if (args != null) {
            for (String arg : args) {
                if (arg != null && !arg.trim().isEmpty()) {
                    // 启动参数整串作为脚本的入参，如 start-service.sh version=1.1.3-SNAPSHOT.jar
                    command.add(arg);
                }
            }
        }
        return command;
    }

    private void collect(InputStream inputStream, StringBuilder output) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, processCharset))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append('\n');
            }
        } catch (Exception ignored) {
            // 进程被强制终止时流可能已关闭，忽略即可
        }
    }

    private String truncate(String text) {
        if (text.length() <= MAX_OUTPUT_LENGTH) {
            return text;
        }
        return "…（已省略前 " + (text.length() - MAX_OUTPUT_LENGTH) + " 个字符）\n"
                + text.substring(text.length() - MAX_OUTPUT_LENGTH);
    }

    private Charset resolveProcessCharset() {
        String nativeEncoding = System.getProperty("native.encoding");
        if (nativeEncoding != null && !nativeEncoding.trim().isEmpty()) {
            try {
                return Charset.forName(nativeEncoding);
            } catch (Exception ignored) {
                // 退回 UTF-8
            }
        }
        return StandardCharsets.UTF_8;
    }

    /** 一次脚本执行的结果 */
    public static class ExecResult {

        private final String command;
        private final int exitCode;
        private final String output;
        private final long durationMs;

        public ExecResult(String command, int exitCode, String output, long durationMs) {
            this.command = command;
            this.exitCode = exitCode;
            this.output = output;
            this.durationMs = durationMs;
        }

        public String command() {
            return command;
        }

        public int exitCode() {
            return exitCode;
        }

        public String output() {
            return output;
        }

        public long durationMs() {
            return durationMs;
        }
    }
}
