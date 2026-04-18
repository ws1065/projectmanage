package com.projectman.backend.report.controller;

import com.projectman.backend.report.enums.ScopeType;
import com.projectman.backend.report.service.DashboardQueryService;
import com.projectman.backend.report.vo.BurndownReportVO;
import com.projectman.backend.report.vo.TeamLoadSnapshotVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final DashboardQueryService dashboardQueryService;

    public ReportController(DashboardQueryService dashboardQueryService) {
        this.dashboardQueryService = dashboardQueryService;
    }

    @GetMapping("/burndown")
    public BurndownReportVO getBurndown(@RequestParam ScopeType scopeType) {
        return dashboardQueryService.getBurndown(scopeType);
    }

    @GetMapping("/team-load")
    public TeamLoadSnapshotVO getTeamLoad(@RequestParam ScopeType scopeType,
                                          @RequestParam String teamCode) {
        return dashboardQueryService.getTeamLoad(scopeType, teamCode);
    }
}
