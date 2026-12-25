package com.study.wsm.service;

import com.study.wsm.dto.NameCount;
import com.study.wsm.dto.OverviewStatResponse;
import com.study.wsm.dto.ProjectSummaryItem;
import com.study.wsm.entity.ProjectEntity;
import com.study.wsm.entity.WorkPackageEntity;
import com.study.wsm.repository.ProjectRepository;
import com.study.wsm.repository.TimeEntryRepository;
import com.study.wsm.repository.WorkPackageRepository;
import com.study.wsm.support.Hours;
import com.study.wsm.support.WeekUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 全局概览统计：项目分布、整体进度、工时总量、风险项目、人员负载 TOP。
 */
@Service
public class OverviewStatService {

    private final ProjectSummaryService projectSummaryService;
    private final ProjectRepository projectRepository;
    private final WorkPackageRepository workPackageRepository;
    private final TimeEntryRepository timeEntryRepository;
    private final WorkloadService workloadService;

    public OverviewStatService(ProjectSummaryService projectSummaryService,
                               ProjectRepository projectRepository,
                               WorkPackageRepository workPackageRepository,
                               TimeEntryRepository timeEntryRepository,
                               WorkloadService workloadService) {
        this.projectSummaryService = projectSummaryService;
        this.projectRepository = projectRepository;
        this.workPackageRepository = workPackageRepository;
        this.timeEntryRepository = timeEntryRepository;
        this.workloadService = workloadService;
    }

    public OverviewStatResponse stat() {
        List<ProjectSummaryItem> items = projectSummaryService.summary(null, null, null);
        List<ProjectEntity> projects = projectRepository.findAll();

        LocalDate today = LocalDate.now();
        int overdueProjectCount = 0;
        int riskyProjectCount = 0;
        double totalEstimate = 0D;
        double totalLogged = 0D;
        for (ProjectSummaryItem item : items) {
            totalEstimate += item.estimateHours();
            totalLogged += item.loggedHours();
            if (!"正常".equals(item.riskLevel())) {
                riskyProjectCount++;
            }
            if (item.planEnd() != null && item.planEnd().isBefore(today)
                    && !"已完成".equals(item.status())) {
                overdueProjectCount++;
            }
        }

        List<WorkPackageEntity> allWorkPackages = workPackageRepository.findAll();
        long closedTasks = allWorkPackages.stream()
                .filter(item -> "CLOSED".equalsIgnoreCase(item.getStatus()))
                .count();

        List<ProjectSummaryItem> attentionProjects = items.stream()
                .filter(item -> !"正常".equals(item.riskLevel()))
                .sorted(Comparator.comparing(item -> "高".equals(item.riskLevel()) ? 0 : 1))
                .limit(6)
                .toList();

        LocalDate windowStart = WeekUtils.mondayOf(today).minusWeeks(3);

        return new OverviewStatResponse(
                items.size(),
                groupBy(projects, ProjectEntity::getStatus),
                groupBy(projects, ProjectEntity::getStage),
                groupBy(projects, ProjectEntity::getProjectType),
                Hours.round1(totalEstimate),
                Hours.round1(totalLogged),
                Hours.percent(closedTasks, allWorkPackages.size()),
                overdueProjectCount,
                riskyProjectCount,
                Hours.weeklyTrend(timeEntryRepository.findAll(), windowStart, 4),
                workloadService.topLoads(5),
                attentionProjects);
    }

    private List<NameCount> groupBy(List<ProjectEntity> projects,
                                    java.util.function.Function<ProjectEntity, String> classifier) {
        Map<String, Long> counter = new LinkedHashMap<>();
        for (ProjectEntity project : projects) {
            String key = classifier.apply(project);
            if (!StringUtils.hasText(key)) {
                key = "未填写";
            }
            counter.merge(key, 1L, Long::sum);
        }
        List<NameCount> result = new ArrayList<>(counter.size());
        counter.forEach((name, count) -> result.add(new NameCount(name, count)));
        result.sort(Comparator.comparingLong(NameCount::count).reversed());
        return result;
    }
}
