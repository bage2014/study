package com.study.wsm.controller;

import com.study.wsm.dto.WorkloadResponse;
import com.study.wsm.service.WorkloadService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/workload")
public class WorkloadController {

    private final WorkloadService workloadService;

    public WorkloadController(WorkloadService workloadService) {
        this.workloadService = workloadService;
    }

    /** 人员负载：weekStart 缺省为本周一，weeks 缺省取配置值（默认 4 周） */
    @GetMapping
    public WorkloadResponse workload(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart,
            @RequestParam(required = false) Integer weeks) {
        return workloadService.workload(weekStart, weeks);
    }
}
