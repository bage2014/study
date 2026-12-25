package com.study.wsm.controller;

import com.study.wsm.dto.OverviewResponse;
import com.study.wsm.dto.ProjectSummaryItem;
import com.study.wsm.service.ProjectSummaryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectSummaryService projectSummaryService;

    public ProjectController(ProjectSummaryService projectSummaryService) {
        this.projectSummaryService = projectSummaryService;
    }

    /** 项目汇总列表：关键字（编号/名称/负责人/成员）、状态、负责人过滤 */
    @GetMapping("/summary")
    public List<ProjectSummaryItem> summary(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(required = false) String owner) {
        return projectSummaryService.summary(keyword, status, owner);
    }

    /** 单项目概览 */
    @GetMapping("/{code}/overview")
    public OverviewResponse overview(@PathVariable String code) {
        return projectSummaryService.overview(code);
    }
}
