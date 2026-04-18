package com.projectman.backend.report.controller;

import com.projectman.backend.report.enums.ScopeType;
import com.projectman.backend.report.service.DashboardQueryService;
import com.projectman.backend.report.service.ReportExportService;
import com.projectman.backend.report.vo.BurndownReportVO;
import com.projectman.backend.report.vo.TeamLoadSnapshotVO;
import com.projectman.backend.session.service.PermissionService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final DashboardQueryService dashboardQueryService;
    private final ReportExportService reportExportService;
    private final PermissionService permissionService;

    public ReportController(DashboardQueryService dashboardQueryService,
                            ReportExportService reportExportService,
                            PermissionService permissionService) {
        this.dashboardQueryService = dashboardQueryService;
        this.reportExportService = reportExportService;
        this.permissionService = permissionService;
    }

    @GetMapping("/burndown")
    public BurndownReportVO getBurndown(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                        @RequestParam ScopeType scopeType) {
        permissionService.assertPermission(actorId, "VIEW_DASHBOARD");
        return dashboardQueryService.getBurndown(scopeType);
    }

    @GetMapping("/team-load")
    public TeamLoadSnapshotVO getTeamLoad(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                          @RequestParam ScopeType scopeType,
                                          @RequestParam String teamCode) {
        permissionService.assertPermission(actorId, "VIEW_DASHBOARD");
        return dashboardQueryService.getTeamLoad(scopeType, teamCode);
    }

    @GetMapping("/export/requirements")
    public ResponseEntity<ByteArrayResource> exportRequirements(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                                                @RequestParam(required = false) String requirementType,
                                                                @RequestParam(required = false) String keyword,
                                                                @RequestParam(defaultValue = "csv") String format) {
        permissionService.assertPermission(actorId, "EXPORT_REPORTS");
        byte[] payload = reportExportService.exportRequirementSummary(requirementType, keyword, format);
        return exportResponse("requirements-summary", format, payload);
    }

    @GetMapping("/export/tasks")
    public ResponseEntity<ByteArrayResource> exportTasks(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                                         @RequestParam(required = false) Long requirementId,
                                                         @RequestParam(required = false) Long assigneeUserId,
                                                         @RequestParam(required = false) String status,
                                                         @RequestParam(required = false) String keyword,
                                                         @RequestParam(defaultValue = "csv") String format) {
        permissionService.assertPermission(actorId, "EXPORT_REPORTS");
        byte[] payload = reportExportService.exportTaskSummary(requirementId, assigneeUserId, status, keyword, format);
        return exportResponse("tasks-summary", format, payload);
    }

    @GetMapping("/export/burndown")
    public ResponseEntity<ByteArrayResource> exportBurndown(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                                            @RequestParam ScopeType scopeType,
                                                            @RequestParam(defaultValue = "csv") String format) {
        permissionService.assertPermission(actorId, "EXPORT_REPORTS");
        byte[] payload = reportExportService.exportBurndown(scopeType, format);
        return exportResponse("burndown", format, payload);
    }

    @GetMapping("/export/team-load")
    public ResponseEntity<ByteArrayResource> exportTeamLoad(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                                            @RequestParam ScopeType scopeType,
                                                            @RequestParam String teamCode,
                                                            @RequestParam(defaultValue = "csv") String format) {
        permissionService.assertPermission(actorId, "EXPORT_REPORTS");
        byte[] payload = reportExportService.exportTeamLoad(scopeType, teamCode, format);
        return exportResponse("team-load", format, payload);
    }

    private ResponseEntity<ByteArrayResource> exportResponse(String baseFileName, String format, byte[] payload) {
        String normalizedFormat = normalizeFormat(format);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + baseFileName + "." + normalizedFormat + "\"")
            .contentType(MediaType.parseMediaType(resolveContentType(normalizedFormat)))
            .body(new ByteArrayResource(payload));
    }

    private String normalizeFormat(String format) {
        return "xlsx".equalsIgnoreCase(format) ? "xlsx" : "csv";
    }

    private String resolveContentType(String format) {
        return "xlsx".equalsIgnoreCase(format)
            ? "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            : "text/csv";
    }
}
