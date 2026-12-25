package com.study.wsm.service;

import com.study.wsm.config.AppProperties;
import com.study.wsm.dto.WorkloadResponse;
import com.study.wsm.entity.MemberEntity;
import com.study.wsm.entity.TimeEntryEntity;
import com.study.wsm.entity.WorkPackageEntity;
import com.study.wsm.repository.MemberRepository;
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
 * 人员负载视图（开源底座通常缺失或收费，故由薄层自研）。
 * 负载率 =（该周已登记工时 + 该周到期未完成工作项的剩余预估工时）/ 该成员周可用工时。
 */
@Service
public class WorkloadService {

    private final MemberRepository memberRepository;
    private final WorkPackageRepository workPackageRepository;
    private final TimeEntryRepository timeEntryRepository;
    private final AppProperties appProperties;

    public WorkloadService(MemberRepository memberRepository,
                           WorkPackageRepository workPackageRepository,
                           TimeEntryRepository timeEntryRepository,
                           AppProperties appProperties) {
        this.memberRepository = memberRepository;
        this.workPackageRepository = workPackageRepository;
        this.timeEntryRepository = timeEntryRepository;
        this.appProperties = appProperties;
    }

    public WorkloadResponse workload(LocalDate weekStart, Integer weeks) {
        int weekCount = weeks == null || weeks <= 0 ? appProperties.getDefaultWorkloadWeeks() : Math.min(weeks, 12);
        LocalDate start = weekStart == null ? WeekUtils.mondayOf(LocalDate.now()) : WeekUtils.mondayOf(weekStart);
        LocalDate currentMonday = WeekUtils.mondayOf(LocalDate.now());
        LocalDate end = WeekUtils.sundayOf(start.plusWeeks(weekCount - 1));

        List<WorkloadResponse.WeekInfo> weekInfos = new ArrayList<>(weekCount);
        for (int i = 0; i < weekCount; i++) {
            LocalDate itemStart = start.plusWeeks(i);
            weekInfos.add(new WorkloadResponse.WeekInfo(WeekUtils.label(itemStart), itemStart,
                    WeekUtils.sundayOf(itemStart), itemStart.equals(currentMonday)));
        }

        Map<String, MemberEntity> members = new LinkedHashMap<>();
        for (MemberEntity member : memberRepository.findAllByOrderByNameAsc()) {
            members.put(member.getName(), member);
        }

        List<WorkPackageEntity> openWorkPackages = workPackageRepository.findAll().stream()
                .filter(item -> !"CLOSED".equalsIgnoreCase(item.getStatus()))
                .filter(item -> StringUtils.hasText(item.getAssignee()))
                .toList();
        // 成员兜底：工作项负责人必须出现在负载表中
        openWorkPackages.forEach(item -> members.computeIfAbsent(item.getAssignee(), name -> {
            MemberEntity member = new MemberEntity();
            member.setName(name);
            member.setWeeklyCapacityHours(appProperties.getWeeklyCapacityHours());
            return member;
        }));

        Map<String, Double> loggedByWorkPackage = Hours.loggedByWorkPackage(timeEntryRepository.findAll());
        List<TimeEntryEntity> windowEntries = timeEntryRepository.findByWorkDateBetween(start, end);

        List<WorkloadResponse.Row> rows = new ArrayList<>();
        for (MemberEntity member : members.values()) {
            double capacity = member.getWeeklyCapacityHours() == null
                    ? appProperties.getWeeklyCapacityHours() : member.getWeeklyCapacityHours();
            double[] logged = new double[weekCount];
            double[] planned = new double[weekCount];

            for (TimeEntryEntity entry : windowEntries) {
                if (!member.getName().equals(entry.getMemberName())) {
                    continue;
                }
                int index = WeekUtils.weekIndexOf(entry.getWorkDate(), start, weekCount);
                if (index >= 0) {
                    logged[index] += entry.getHours() == null ? 0D : entry.getHours();
                }
            }
            for (WorkPackageEntity workPackage : openWorkPackages) {
                if (!member.getName().equals(workPackage.getAssignee())) {
                    continue;
                }
                double remaining = Hours.remainingHours(workPackage, loggedByWorkPackage);
                // 未设置截止日的工作项归入窗口首周，避免剩余工时被丢弃
                int index = workPackage.getDueDate() == null ? 0
                        : WeekUtils.weekIndexOf(workPackage.getDueDate(), start, weekCount);
                if (index >= 0) {
                    planned[index] += remaining;
                }
            }

            List<WorkloadResponse.Cell> cells = new ArrayList<>(weekCount);
            double totalLogged = 0D;
            double totalPlanned = 0D;
            for (int i = 0; i < weekCount; i++) {
                double loggedHours = Hours.round1(logged[i]);
                double plannedHours = Hours.round1(planned[i]);
                int loadPercent = Hours.percent(logged[i] + planned[i], capacity);
                totalLogged += loggedHours;
                totalPlanned += plannedHours;
                cells.add(new WorkloadResponse.Cell(weekInfos.get(i).label(), loggedHours, plannedHours,
                        loadPercent, level(loadPercent)));
            }
            int avgLoadPercent = Hours.percent(totalLogged + totalPlanned, capacity * weekCount);
            rows.add(new WorkloadResponse.Row(member.getName(), member.getRole(), Hours.round1(capacity),
                    Hours.round1(totalLogged), Hours.round1(totalPlanned), avgLoadPercent,
                    level(avgLoadPercent), cells));
        }
        rows.sort(Comparator.comparingInt(WorkloadResponse.Row::avgLoadPercent).reversed()
                .thenComparing(WorkloadResponse.Row::memberName));
        return new WorkloadResponse(start, weekCount, weekInfos, rows);
    }

    /** 概览页「负载 TOP」：默认取当前自然周 */
    public List<WorkloadResponse.LoadItem> topLoads(int limit) {
        return workload(null, 1).rows().stream()
                .limit(limit)
                .map(row -> new WorkloadResponse.LoadItem(row.memberName(), row.avgLoadPercent(),
                        Hours.round1(row.totalLoggedHours() + row.totalPlannedHours()), row.level()))
                .toList();
    }

    private String level(int loadPercent) {
        if (loadPercent >= 100) {
            return "超载";
        }
        if (loadPercent >= 80) {
            return "饱和";
        }
        return loadPercent > 0 ? "正常" : "空闲";
    }
}
