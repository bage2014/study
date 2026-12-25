package com.study.wsm.controller;

import com.study.wsm.dto.OverviewStatResponse;
import com.study.wsm.service.OverviewStatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/overview")
public class OverviewController {

    private final OverviewStatService overviewStatService;

    public OverviewController(OverviewStatService overviewStatService) {
        this.overviewStatService = overviewStatService;
    }

    /** 全局概览统计 */
    @GetMapping("/stat")
    public OverviewStatResponse stat() {
        return overviewStatService.stat();
    }
}
