package com.study.wsm.service;

import com.study.wsm.client.OpenProjectClient;
import com.study.wsm.client.model.RemoteMember;
import com.study.wsm.client.model.RemoteProject;
import com.study.wsm.client.model.RemoteSnapshot;
import com.study.wsm.client.model.RemoteTimeEntry;
import com.study.wsm.client.model.RemoteWorkPackage;
import com.study.wsm.config.AppProperties;
import com.study.wsm.dto.SyncResult;
import com.study.wsm.entity.MemberEntity;
import com.study.wsm.entity.ProjectEntity;
import com.study.wsm.entity.TimeEntryEntity;
import com.study.wsm.entity.WorkPackageEntity;
import com.study.wsm.repository.MemberRepository;
import com.study.wsm.repository.ProjectRepository;
import com.study.wsm.repository.TimeEntryRepository;
import com.study.wsm.repository.WorkPackageRepository;
import com.study.wsm.support.MemberNames;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * 同步服务：把 OpenProject 快照 upsert 到薄层本地库。
 * 报表类接口只读本地库，避免每次查看报表都压底座。
 */
@Service
public class OpenProjectSyncService {

    private static final Logger log = LoggerFactory.getLogger(OpenProjectSyncService.class);

    private final OpenProjectClient openProjectClient;
    private final ProjectRepository projectRepository;
    private final WorkPackageRepository workPackageRepository;
    private final TimeEntryRepository timeEntryRepository;
    private final MemberRepository memberRepository;
    private final AppProperties appProperties;

    public OpenProjectSyncService(OpenProjectClient openProjectClient,
                                  ProjectRepository projectRepository,
                                  WorkPackageRepository workPackageRepository,
                                  TimeEntryRepository timeEntryRepository,
                                  MemberRepository memberRepository,
                                  AppProperties appProperties) {
        this.openProjectClient = openProjectClient;
        this.projectRepository = projectRepository;
        this.workPackageRepository = workPackageRepository;
        this.timeEntryRepository = timeEntryRepository;
        this.memberRepository = memberRepository;
        this.appProperties = appProperties;
    }

    @Transactional
    public SyncResult sync() {
        String mode = openProjectClient.mode();
        RemoteSnapshot snapshot = openProjectClient.fetchSnapshot();
        LocalDateTime now = LocalDateTime.now();

        Map<String, ProjectEntity> projectCache = new LinkedHashMap<>();
        for (RemoteProject remote : snapshot.projects()) {
            if (!StringUtils.hasText(remote.code())) {
                continue;
            }
            projectCache.put(remote.code(), upsertProject(remote, mode, now));
        }
        for (RemoteWorkPackage remote : snapshot.workPackages()) {
            upsertWorkPackage(remote);
        }
        for (RemoteTimeEntry remote : snapshot.timeEntries()) {
            upsertTimeEntry(remote);
        }
        ensureMembers(snapshot);

        log.info("同步完成：[{}] 项目 {} 个，工作项 {} 个，工时 {} 条，成员 {} 人", mode,
                snapshot.projects().size(), snapshot.workPackages().size(),
                snapshot.timeEntries().size(), snapshot.members().size());
        return new SyncResult(mode, snapshot.projects().size(), snapshot.workPackages().size(),
                snapshot.timeEntries().size(), snapshot.members().size(), now);
    }

    private ProjectEntity upsertProject(RemoteProject remote, String mode, LocalDateTime now) {
        ProjectEntity entity = projectRepository.findByCode(remote.code()).orElseGet(ProjectEntity::new);
        entity.setCode(remote.code());
        entity.setName(remote.name());
        if (StringUtils.hasText(remote.projectType())) {
            entity.setProjectType(remote.projectType());
        }
        if (StringUtils.hasText(remote.owner())) {
            entity.setOwner(remote.owner());
        }
        if (remote.planStart() != null) {
            entity.setPlanStart(remote.planStart());
        }
        if (remote.planEnd() != null) {
            entity.setPlanEnd(remote.planEnd());
        }
        if (StringUtils.hasText(remote.stage())) {
            entity.setStage(remote.stage());
        }
        if (StringUtils.hasText(remote.status())) {
            entity.setStatus(remote.status());
        }
        if (remote.plannedHours() != null) {
            entity.setPlannedHours(remote.plannedHours());
        }
        if (StringUtils.hasText(remote.members())) {
            entity.setMembers(remote.members());
        }
        if (StringUtils.hasText(remote.description())) {
            entity.setDescription(remote.description());
        }
        entity.setSource(mode);
        entity.setUpdatedAt(now);
        return projectRepository.save(entity);
    }

    private void upsertWorkPackage(RemoteWorkPackage remote) {
        if (!StringUtils.hasText(remote.externalId())) {
            return;
        }
        WorkPackageEntity entity = workPackageRepository.findByExternalId(remote.externalId())
                .orElseGet(WorkPackageEntity::new);
        entity.setExternalId(remote.externalId());
        entity.setProjectCode(remote.projectCode());
        entity.setSubject(remote.subject());
        entity.setAssignee(remote.assignee());
        entity.setStatus(remote.status());
        entity.setType(remote.type());
        entity.setEstimatedHours(remote.estimatedHours() == null ? 0D : remote.estimatedHours());
        entity.setStartDate(remote.startDate());
        entity.setDueDate(remote.dueDate());
        workPackageRepository.save(entity);
    }

    private void upsertTimeEntry(RemoteTimeEntry remote) {
        if (!StringUtils.hasText(remote.externalId()) || remote.workDate() == null) {
            return;
        }
        TimeEntryEntity entity = timeEntryRepository.findByExternalId(remote.externalId())
                .orElseGet(TimeEntryEntity::new);
        entity.setExternalId(remote.externalId());
        entity.setProjectCode(remote.projectCode());
        entity.setWorkPackageExternalId(remote.workPackageExternalId());
        entity.setMemberName(remote.memberName());
        entity.setWorkDate(remote.workDate());
        entity.setHours(remote.hours() == null ? 0D : remote.hours());
        entity.setActivity(remote.activity());
        timeEntryRepository.save(entity);
    }

    private void ensureMembers(RemoteSnapshot snapshot) {
        Map<String, RemoteMember> remoteMembers = new LinkedHashMap<>();
        for (RemoteMember member : snapshot.members()) {
            if (StringUtils.hasText(member.name())) {
                remoteMembers.put(member.name(), member);
            }
        }
        Set<String> names = new LinkedHashSet<>(remoteMembers.keySet());
        snapshot.projects().forEach(project -> names.addAll(MemberNames.split(project.members())));
        snapshot.workPackages().forEach(item -> {
            if (StringUtils.hasText(item.assignee())) {
                names.add(item.assignee());
            }
        });
        snapshot.timeEntries().forEach(item -> {
            if (StringUtils.hasText(item.memberName())) {
                names.add(item.memberName());
            }
        });
        for (String name : names) {
            MemberEntity entity = memberRepository.findByName(name).orElseGet(MemberEntity::new);
            entity.setName(name);
            RemoteMember remote = remoteMembers.get(name);
            if (remote != null) {
                entity.setRole(remote.role());
                entity.setEmail(remote.email());
                entity.setWeeklyCapacityHours(remote.weeklyCapacityHours() != null
                        ? remote.weeklyCapacityHours() : appProperties.getWeeklyCapacityHours());
            } else if (entity.getWeeklyCapacityHours() == null) {
                entity.setWeeklyCapacityHours(appProperties.getWeeklyCapacityHours());
            }
            memberRepository.save(entity);
        }
    }
}
