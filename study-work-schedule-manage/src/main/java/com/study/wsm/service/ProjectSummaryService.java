package com.study.wsm.service;

import com.study.wsm.dto.NameCount;
import com.study.wsm.dto.OverviewResponse;
import com.study.wsm.dto.ProjectSummaryItem;
import com.study.wsm.entity.ProjectEntity;
import com.study.wsm.entity.TimeEntryEntity;
import com.study.wsm.entity.WorkPackageEntity;
import com.study.wsm.repository.ProjectRepository;
import com.study.wsm.repository.TimeEntryRepository;
import com.study.wsm.repository.WorkPackageRepository;
import com.study.wsm.support.Hours;
import com.study.wsm.support.WeekUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 项目汇总与单项目概览。所有数据来自薄层本地快照，不做实时远端查询。
 */
@Service
public class ProjectSummaryService {

    private static final Map<String, String> STATUS_LABELS = Map.of(
            "OPEN", "未开始",
            "IN_PROGRESS", "进行中",
            "CLOSED", "已完成");
    private static final Map<String, String> TYPE_LABELS = Map.of(
            "TASK", "任务",
            "BUG", "缺陷",
            "FEATURE", "需求",
            "MILESTONE", "里程碑");

    private final ProjectRepository projectRepository;
    private final WorkPackageRepository workPackageRepository;
    private final TimeEntryRepository timeEntryRepository;

    public ProjectSummaryService(ProjectRepository projectRepository,
                                 WorkPackageRepository workPackageRepository,
                                 TimeEntryRepository timeEntryRepository) {
        this.projectRepository = projectRepository;
        this.workPackageRepository = workPackageRepository;
        this.timeEntryRepository = timeEntryRepository;
    }

    /** 项目汇总列表，支持关键字（编号/名称/负责人/成员）与状态、负责人过滤 */
    public List<ProjectSummaryItem> summary(String keyword, String status, String owner) {
        List<ProjectSummaryItem> items = new ArrayList<>();
        for (ProjectEntity project : projectRepository.findAllByOrderByCodeAsc()) {
            if (!matchesKeyword(project, keyword) || !matches(status, project.getStatus())
                    || !matches(owner, project.getOwner())) {
                continue;
            }
            items.add(build(project,
                    workPackageRepository.findByProjectCode(project.getCode()),
                    timeEntryRepository.findByProjectCode(project.getCode())));
        }
        items.sort(Comparator.comparingInt((ProjectSummaryItem item) -> riskWeight(item.riskLevel()))
                .thenComparing(ProjectSummaryItem::code));
        return items;
    }

    public ProjectSummaryItem summaryOf(String code) {
        ProjectEntity project = requireProject(code);
        return build(project,
                workPackageRepository.findByProjectCode(code),
                timeEntryRepository.findByProjectCode(code));
    }

    /** 单项目概览：汇总 + 状态分布 + 近 4 周工时趋势 + 工作项 + 成员工时 */
    public OverviewResponse overview(String code) {
        ProjectEntity project = requireProject(code);
        List<WorkPackageEntity> workPackages = workPackageRepository.findByProjectCode(code);
        List<TimeEntryEntity> entries = timeEntryRepository.findByProjectCode(code);
        ProjectSummaryItem summaryItem = build(project, workPackages, entries);

        Map<String, Long> statusCounter = new LinkedHashMap<>();
        STATUS_LABELS.keySet().forEach(key -> statusCounter.put(key, 0L));
        Map<String, Long> typeCounter = new LinkedHashMap<>();
        TYPE_LABELS.keySet().forEach(key -> typeCounter.put(key, 0L));
        for (WorkPackageEntity workPackage : workPackages) {
            statusCounter.merge(workPackage.getStatus(), 1L, Long::sum);
            typeCounter.merge(workPackage.getType(), 1L, Long::sum);
        }

        LocalDate windowStart = WeekUtils.mondayOf(LocalDate.now()).minusWeeks(3);

        Map<String, Double> loggedByWorkPackage = Hours.loggedByWorkPackage(entries);
        LocalDate today = LocalDate.now();
        List<OverviewResponse.WorkPackageView> workPackageViews = workPackages.stream()
                .sorted(Comparator.comparing(WorkPackageEntity::getDueDate,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(item -> new OverviewResponse.WorkPackageView(
                        item.getExternalId(),
                        item.getSubject(),
                        item.getAssignee(),
                        STATUS_LABELS.getOrDefault(item.getStatus(), item.getStatus()),
                        TYPE_LABELS.getOrDefault(item.getType(), item.getType()),
                        Hours.round1(item.getEstimatedHours() == null ? 0D : item.getEstimatedHours()),
                        Hours.round1(loggedByWorkPackage.getOrDefault(item.getExternalId(), 0D)),
                        Hours.remainingHours(item, loggedByWorkPackage),
                        item.getDueDate(),
                        item.getDueDate() != null && item.getDueDate().isBefore(today)
                                && !"CLOSED".equalsIgnoreCase(item.getStatus())))
                .toList();

        Map<String, Double> loggedByMember = new LinkedHashMap<>();
        entries.forEach(entry -> loggedByMember.merge(entry.getMemberName(),
                entry.getHours() == null ? 0D : entry.getHours(), Double::sum));
        Map<String, Double> remainingByMember = new LinkedHashMap<>();
        Map<String, Integer> openTasksByMember = new LinkedHashMap<>();
        for (WorkPackageEntity item : workPackages) {
            if (!StringUtils.hasText(item.getAssignee())) {
                continue;
            }
            remainingByMember.merge(item.getAssignee(), Hours.remainingHours(item, loggedByWorkPackage), Double::sum);
            if (!"CLOSED".equalsIgnoreCase(item.getStatus())) {
                openTasksByMember.merge(item.getAssignee(), 1, Integer::sum);
            }
        }
        List<String> memberNames = new ArrayList<>(loggedByMember.keySet());
        remainingByMember.keySet().forEach(name -> {
            if (!memberNames.contains(name)) {
                memberNames.add(name);
            }
        });
        List<OverviewResponse.MemberCost> memberCosts = memberNames.stream()
                .map(name -> new OverviewResponse.MemberCost(
                        name,
                        Hours.round1(loggedByMember.getOrDefault(name, 0D)),
                        Hours.round1(remainingByMember.getOrDefault(name, 0D)),
                        openTasksByMember.getOrDefault(name, 0)))
                .sorted(Comparator.comparingDouble(OverviewResponse.MemberCost::loggedHours).reversed())
                .toList();

        return new OverviewResponse(
                summaryItem,
                toNameCounts(statusCounter, STATUS_LABELS),
                toNameCounts(typeCounter, TYPE_LABELS),
                Hours.weeklyTrend(entries, windowStart, 4),
                workPackageViews,
                memberCosts);
    }

    private List<NameCount> toNameCounts(Map<String, Long> counter, Map<String, String> labels) {
        return counter.entrySet().stream()
                .map(entry -> new NameCount(labels.getOrDefault(entry.getKey(), entry.getKey()), entry.getValue()))
                .toList();
    }

    private ProjectSummaryItem build(ProjectEntity project, List<WorkPackageEntity> workPackages,
                                     List<TimeEntryEntity> entries) {
        LocalDate today = LocalDate.now();
        int total = workPackages.size();
        int closed = 0;
        int inProgress = 0;
        int open = 0;
        int overdue = 0;
        double estimatedSum = 0D;
        for (WorkPackageEntity workPackage : workPackages) {
            if ("CLOSED".equalsIgnoreCase(workPackage.getStatus())) {
                closed++;
            } else if ("IN_PROGRESS".equalsIgnoreCase(workPackage.getStatus())) {
                inProgress++;
                open++;
            } else {
                open++;
            }
            if (workPackage.getDueDate() != null && workPackage.getDueDate().isBefore(today)
                    && !"CLOSED".equalsIgnoreCase(workPackage.getStatus())) {
                overdue++;
            }
            estimatedSum += workPackage.getEstimatedHours() == null ? 0D : workPackage.getEstimatedHours();
        }
        double logged = entries.stream().mapToDouble(entry -> entry.getHours() == null ? 0D : entry.getHours()).sum();
        double estimate = project.getPlannedHours() != null && project.getPlannedHours() > 0
                ? project.getPlannedHours() : estimatedSum;

        int progress = total > 0 ? Hours.percent(closed, total)
                : ("已完成".equals(project.getStatus()) ? 100 : 0);
        Risk risk = assessRisk(project, total, closed, overdue, estimate, logged);

        return new ProjectSummaryItem(
                project.getCode(),
                project.getName(),
                project.getProjectType(),
                project.getOwner(),
                project.getStage(),
                project.getStatus(),
                project.getPlanStart(),
                project.getPlanEnd(),
                Hours.round1(estimate),
                Hours.round1(logged),
                total,
                closed,
                inProgress,
                open,
                overdue,
                progress,
                Hours.percent(logged, estimate),
                risk.level(),
                risk.reason(),
                project.getMembers());
    }

    private Risk assessRisk(ProjectEntity project, int total, int closed, int overdue,
                            double estimate, double logged) {
        LocalDate today = LocalDate.now();
        String level = "正常";
        String reason = "按计划推进";
        int severity = 0;
        boolean unfinished = total == 0 || closed < total;

        if (project.getPlanEnd() != null && today.isAfter(project.getPlanEnd()) && unfinished) {
            level = "高";
            reason = "已超计划结束日期 " + project.getPlanEnd();
            severity = 2;
        }
        if (overdue > 0) {
            double overdueRatio = total == 0 ? 1D : (double) overdue / total;
            if (severity < 2 && overdueRatio >= 0.3D) {
                level = "高";
                reason = overdue + " 个工作项已逾期";
                severity = 2;
            } else if (severity < 1) {
                level = "中";
                reason = overdue + " 个工作项已逾期";
                severity = 1;
            }
        }
        if (severity < 1 && unfinished && project.getPlanStart() != null && project.getPlanEnd() != null
                && today.isAfter(project.getPlanStart()) && today.isBefore(project.getPlanEnd()) && total > 0) {
            long totalDays = ChronoUnit.DAYS.between(project.getPlanStart(), project.getPlanEnd());
            long elapsedDays = ChronoUnit.DAYS.between(project.getPlanStart(), today);
            int planProgress = totalDays > 0 ? (int) (elapsedDays * 100 / totalDays) : 0;
            int actualProgress = Hours.percent(closed, total);
            if (planProgress - actualProgress >= 20) {
                level = "中";
                reason = "进度滞后：计划 " + planProgress + "%，实际 " + actualProgress + "%";
                severity = 1;
            }
        }
        if (severity < 2 && unfinished && estimate > 0 && logged > estimate) {
            level = "高";
            reason = "工时已超预估（" + Hours.round1(logged) + "/" + Hours.round1(estimate) + "）";
        }
        return new Risk(level, reason);
    }

    private ProjectEntity requireProject(String code) {
        return projectRepository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("项目不存在：" + code));
    }

    private boolean matchesKeyword(ProjectEntity project, String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return true;
        }
        String key = keyword.trim();
        return contains(project.getCode(), key) || contains(project.getName(), key)
                || contains(project.getOwner(), key) || contains(project.getMembers(), key);
    }

    private boolean matches(String filter, String value) {
        return !StringUtils.hasText(filter) || filter.trim().equals(value);
    }

    private boolean contains(String source, String key) {
        return source != null && source.contains(key);
    }

    private int riskWeight(String level) {
        return switch (level == null ? "" : level) {
            case "高" -> 0;
            case "中" -> 1;
            default -> 2;
        };
    }

    private record Risk(String level, String reason) {
    }
}
