package com.projectman.backend.report.controller;

import com.projectman.backend.report.enums.ScopeType;
import com.projectman.backend.report.service.DashboardQueryService;
import com.projectman.backend.report.service.ReportExportService;
import com.projectman.backend.report.vo.BurndownReportVO;
import com.projectman.backend.report.vo.TeamLoadSnapshotVO;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final DashboardQueryService dashboardQueryService;
    private final ReportExportService reportExportService;

    public ReportController(DashboardQueryService dashboardQueryService,
                            ReportExportService reportExportService) {
        this.dashboardQueryService = dashboardQueryService;
        this.reportExportService = reportExportService;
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

    @GetMapping("/export/requirements")
    public ResponseEntity<ByteArrayResource> exportRequirements(@RequestParam(required = false) String requirementType,
                                                                @RequestParam(required = false) String keyword) {
        byte[] payload = reportExportService.exportRequirementSummary(requirementType, keyword);
        return csvResponse("requirements-summary.csv", payload);
    }

    @GetMapping("/export/tasks")
    public ResponseEntity<ByteArrayResource> exportTasks(@RequestParam(required = false) Long requirementId,
                                                         @RequestParam(required = false) String status,
                                                         @RequestParam(required = false) String keyword) {
        byte[] payload = reportExportService.exportTaskSummary(requirementId, status, keyword);
        return csvResponse("tasks-summary.csv", payload);
    }

    @GetMapping("/export/burndown")
    public ResponseEntity<ByteArrayResource> exportBurndown(@RequestParam ScopeType scopeType) {
        byte[] payload = reportExportService.exportBurndown(scopeType);
        return csvResponse("burndown.csv", payload);
    }

    @GetMapping("/export/team-load")
    public ResponseEntity<ByteArrayResource> exportTeamLoad(@RequestParam ScopeType scopeType,
                                                            @RequestParam String teamCode) {
        byte[] payload = reportExportService.exportTeamLoad(scopeType, teamCode);
        return csvResponse("team-load.csv", payload);
    }

    private ResponseEntity<ByteArrayResource> csvResponse(String fileName, byte[] payload) {
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
            .contentType(MediaType.parseMediaType("text/csv"))
            .body(new ByteArrayResource(payload));
    }
}
