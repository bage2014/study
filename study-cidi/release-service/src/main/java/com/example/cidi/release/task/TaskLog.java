package com.example.cidi.release.task;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * 任务日志：追加写到文件，前端按 offset 增量拉取。
 */
public class TaskLog implements AutoCloseable {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Path file;
    private final BufferedWriter writer;

    public TaskLog(Path file) throws IOException {
        this.file = file;
        Files.createDirectories(file.getParent());
        this.writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public Path getFile() {
        return file;
    }

    public synchronized void section(String title) {
        line("== " + title + " ==");
    }

    public synchronized void line(String text) {
        try {
            writer.write("[" + LocalTime.now().format(TIME) + "] " + text);
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            throw new IllegalStateException("写任务日志失败：" + e.getMessage(), e);
        }
    }

    @Override
    public synchronized void close() {
        try {
            writer.close();
        } catch (IOException ignored) {
            // 关闭失败不影响任务结果
        }
    }
}
