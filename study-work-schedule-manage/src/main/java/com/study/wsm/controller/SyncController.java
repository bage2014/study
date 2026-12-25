package com.study.wsm.controller;

import com.study.wsm.client.OpenProjectClient;
import com.study.wsm.config.OpenProjectProperties;
import com.study.wsm.dto.SyncResult;
import com.study.wsm.repository.MemberRepository;
import com.study.wsm.repository.ProjectRepository;
import com.study.wsm.repository.TimeEntryRepository;
import com.study.wsm.repository.WorkPackageRepository;
import com.study.wsm.service.OpenProjectSyncService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/sync")
public class SyncController {

    private final OpenProjectSyncService syncService;
    private final OpenProjectClient openProjectClient;
    private final OpenProjectProperties openProjectProperties;
    private final ProjectRepository projectRepository;
    private final WorkPackageRepository workPackageRepository;
    private final TimeEntryRepository timeEntryRepository;
    private final MemberRepository memberRepository;

    public SyncController(OpenProjectSyncService syncService,
                          OpenProjectClient openProjectClient,
                          OpenProjectProperties openProjectProperties,
                          ProjectRepository projectRepository,
                          WorkPackageRepository workPackageRepository,
                          TimeEntryRepository timeEntryRepository,
                          MemberRepository memberRepository) {
        this.syncService = syncService;
        this.openProjectClient = openProjectClient;
        this.openProjectProperties = openProjectProperties;
        this.projectRepository = projectRepository;
        this.workPackageRepository = workPackageRepository;
        this.timeEntryRepository = timeEntryRepository;
        this.memberRepository = memberRepository;
    }

    /** 手动触发同步：全量拉取 OpenProject 快照并更新本地库 */
    @PostMapping("/openproject")
    public SyncResult sync() {
        return syncService.sync();
    }

    /** 当前数据源与本地快照规模，便于排查是否接上了真实底座 */
    @GetMapping("/status")
    public Map<String, Object> status() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("mode", openProjectClient.mode());
        status.put("baseUrl", openProjectProperties.getBaseUrl());
        status.put("configured", openProjectProperties.isConfigured());
        status.put("projectCount", projectRepository.count());
        status.put("workPackageCount", workPackageRepository.count());
        status.put("timeEntryCount", timeEntryRepository.count());
        status.put("memberCount", memberRepository.count());
        return status;
    }
}
