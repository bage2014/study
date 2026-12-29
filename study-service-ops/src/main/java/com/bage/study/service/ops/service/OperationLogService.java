package com.bage.study.service.ops.service;

import com.bage.study.service.ops.support.OperationLogger;
import com.bage.study.service.ops.web.ShellDtos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 读取按天落盘的操作审计日志，供页面按应用和日期查询（最多近 7 天）。
 */
@Service
public class OperationLogService {

    /** 页面可查询的天数（含今天） */
    private static final int KEEP_DAYS = 7;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /** 兼容新格式 app= 与历史格式 target= */
    private static final Pattern LINE_PATTERN = Pattern.compile(
            "^(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3}).*OPERATION - result=(\\S+)"
                    + " user=(\\S+) ip=(\\S+) action=(\\S+) (?:app|target)=(\\S+) detail=(.*)$");

    private static final int MAX_DETAIL_LENGTH = 500;

    /** 可清理的日志文件：operation / study-service-ops 按天文件 */
    private static final Pattern LOG_FILE_PATTERN =
            Pattern.compile("^(operation|study-service-ops)\\.(\\d{4}-\\d{2}-\\d{2})\\.log$");

    private static final Logger LOG = LoggerFactory.getLogger(OperationLogService.class);

    private final OperationLogger operationLogger;

    public OperationLogService(OperationLogger operationLogger) {
        this.operationLogger = operationLogger;
    }

    public ShellDtos.LogsVO query(String date, String app) {
        LocalDate today = LocalDate.now();
        LocalDate targetDate = parseDate(date, today);
        String targetApp = normalizeApp(app);
        List<String> dates = recentDates(today);
        List<ShellDtos.LogEntryVO> items = readEntries(targetDate, targetApp);
        return new ShellDtos.LogsVO(targetDate.format(DATE_FORMAT), targetApp, dates, items);
    }

    private LocalDate parseDate(String date, LocalDate today) {
        if (date == null || date.trim().isEmpty()) {
            return today;
        }
        LocalDate value;
        try {
            value = LocalDate.parse(date.trim(), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("日期格式不正确：" + date);
        }
        if (value.isAfter(today) || value.isBefore(today.minusDays(KEEP_DAYS - 1L))) {
            throw new IllegalArgumentException("只支持查看近 " + KEEP_DAYS + " 天的操作日志");
        }
        return value;
    }

    /** 近 7 天日期，最新在前 */
    private List<String> recentDates(LocalDate today) {
        List<String> dates = new ArrayList<>();
        for (int i = 0; i < KEEP_DAYS; i++) {
            dates.add(today.minusDays(i).format(DATE_FORMAT));
        }
        return dates;
    }

    private List<ShellDtos.LogEntryVO> readEntries(LocalDate date, String app) {
        Path file = logDir().resolve("operation." + date.format(DATE_FORMAT) + ".log");
        if (!Files.isRegularFile(file)) {
            return Collections.emptyList();
        }
        List<ShellDtos.LogEntryVO> items = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                Matcher matcher = LINE_PATTERN.matcher(line);
                if (!matcher.matches()) {
                    continue;
                }
                String lineApp = matcher.group(6);
                if (!app.isEmpty() && !app.equals(lineApp)) {
                    continue;
                }
                items.add(new ShellDtos.LogEntryVO(matcher.group(1), matcher.group(3), matcher.group(4),
                        matcher.group(2), matcher.group(5), lineApp, truncate(matcher.group(7))));
            }
        } catch (IOException e) {
            throw new IllegalStateException("读取操作日志失败：" + e.getMessage(), e);
        }
        Collections.reverse(items);
        return items;
    }

    /** 统计保留窗口（近 7 天）之前的可删除日志文件，供页面确认 */
    public ShellDtos.LogCleanupVO previewCleanup() {
        LocalDate cutoff = LocalDate.now().minusDays(KEEP_DAYS - 1L);
        return buildCleanupVO(cutoff, oldLogFiles(cutoff));
    }

    /** 删除保留窗口之前的日志文件 */
    public ShellDtos.LogCleanupVO cleanup() {
        LocalDate cutoff = LocalDate.now().minusDays(KEEP_DAYS - 1L);
        List<String> deletedNames = new ArrayList<>();
        long totalBytes = 0L;
        for (Path file : oldLogFiles(cutoff)) {
            long size = sizeOf(file);
            try {
                if (Files.deleteIfExists(file)) {
                    deletedNames.add(file.getFileName().toString());
                    totalBytes += size;
                }
            } catch (IOException e) {
                LOG.warn("删除日志文件失败：{}，原因：{}", file, e.getMessage());
            }
        }
        operationLogger.success("CLEANUP_LOGS", "-", "keepDays=" + KEEP_DAYS
                + " cutoff=" + cutoff.format(DATE_FORMAT) + " deleted=" + deletedNames.size()
                + " files=" + deletedNames);
        return new ShellDtos.LogCleanupVO(KEEP_DAYS, cutoff.format(DATE_FORMAT),
                deletedNames.size(), totalBytes, deletedNames);
    }

    /** 按文件名中的日期筛出早于 cutoff 的 operation / study-service-ops 日志 */
    private List<Path> oldLogFiles(LocalDate cutoff) {
        Path dir = logDir();
        if (!Files.isDirectory(dir)) {
            return Collections.emptyList();
        }
        List<Path> result = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path file : stream) {
                Matcher matcher = LOG_FILE_PATTERN.matcher(file.getFileName().toString());
                if (!matcher.matches() || !Files.isRegularFile(file)) {
                    continue;
                }
                if (LocalDate.parse(matcher.group(2), DATE_FORMAT).isBefore(cutoff)) {
                    result.add(file);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("读取日志目录失败：" + e.getMessage(), e);
        }
        Collections.sort(result);
        return result;
    }

    private ShellDtos.LogCleanupVO buildCleanupVO(LocalDate cutoff, List<Path> files) {
        List<String> names = new ArrayList<>();
        long totalBytes = 0L;
        for (Path file : files) {
            names.add(file.getFileName().toString());
            totalBytes += sizeOf(file);
        }
        return new ShellDtos.LogCleanupVO(KEEP_DAYS, cutoff.format(DATE_FORMAT), names.size(), totalBytes, names);
    }

    private long sizeOf(Path file) {
        try {
            return Files.size(file);
        } catch (IOException e) {
            return 0L;
        }
    }

    /** 与 logback 保持一致：优先 -DLOG_DIR，其次环境变量 LOG_DIR，默认 logs */
    private Path logDir() {
        String dir = System.getProperty("LOG_DIR");
        if (dir == null || dir.trim().isEmpty()) {
            dir = System.getenv("LOG_DIR");
        }
        if (dir == null || dir.trim().isEmpty()) {
            dir = "logs";
        }
        return Paths.get(dir).toAbsolutePath().normalize();
    }

    private String normalizeApp(String app) {
        if (app == null) {
            return "";
        }
        String value = app.trim().replace('\\', '/');
        while (value.startsWith("/")) {
            value = value.substring(1);
        }
        while (value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }

    private String truncate(String detail) {
        if (detail == null) {
            return "";
        }
        return detail.length() <= MAX_DETAIL_LENGTH ? detail : detail.substring(0, MAX_DETAIL_LENGTH) + "…";
    }
}
