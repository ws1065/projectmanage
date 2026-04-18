package com.projectman.backend.report.service;

import com.projectman.backend.common.util.ExcelExportSupport;
import com.projectman.backend.management.service.ManagementQueryService;
import com.projectman.backend.management.vo.RequirementSummaryVO;
import com.projectman.backend.report.enums.ScopeType;
import com.projectman.backend.report.vo.BurndownPointVO;
import com.projectman.backend.report.vo.BurndownReportVO;
import com.projectman.backend.report.vo.TeamLoadMemberVO;
import com.projectman.backend.report.vo.TeamLoadSnapshotVO;
import com.projectman.backend.task.service.TaskWorkspaceService;
import com.projectman.backend.task.vo.TaskSummaryVO;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class ReportExportService {

    private final DashboardQueryService dashboardQueryService;
    private final ManagementQueryService managementQueryService;
    private final TaskWorkspaceService taskWorkspaceService;

    public ReportExportService(DashboardQueryService dashboardQueryService,
                               ManagementQueryService managementQueryService,
                               TaskWorkspaceService taskWorkspaceService) {
        this.dashboardQueryService = dashboardQueryService;
        this.managementQueryService = managementQueryService;
        this.taskWorkspaceService = taskWorkspaceService;
    }

    public byte[] exportRequirementSummary(String requirementType, String keyword, String format) {
        List<RequirementSummaryVO> rows = managementQueryService.listRequirements(requirementType, keyword);
        if (isXlsx(format)) {
            List<? extends List<?>> workbookRows = rows.stream()
                .map(row -> Arrays.asList(
                    row.getRequirementId(),
                    safe(row.getRequirementNo()),
                    safe(row.getTitle()),
                    safe(row.getRequirementType()),
                    safe(row.getCurrentPhase()),
                    safe(row.getStatus()),
                    safe(row.getProjectName()),
                    safe(row.getIterationName()),
                    safe(row.getOwner()),
                    row.getEstimatedHours(),
                    row.getActualHours(),
                    row.getDelayedTaskCount(),
                    safe(row.getPlannedEndTime())
                ))
                .toList();
            return ExcelExportSupport.buildWorkbook("requirements", List.of(
                "requirementId", "requirementNo", "title", "requirementType", "currentPhase", "status",
                "projectName", "iterationName", "owner", "estimatedHours", "actualHours",
                "delayedTaskCount", "plannedEndTime"
            ), workbookRows);
        }

        StringBuilder csv = new StringBuilder();
        csv.append("requirementId,requirementNo,title,requirementType,currentPhase,status,projectName,iterationName,owner,estimatedHours,actualHours,delayedTaskCount,plannedEndTime\n");
        for (RequirementSummaryVO row : rows) {
            csv.append(row.getRequirementId()).append(',')
                .append(escape(row.getRequirementNo())).append(',')
                .append(escape(row.getTitle())).append(',')
                .append(escape(row.getRequirementType())).append(',')
                .append(escape(row.getCurrentPhase())).append(',')
                .append(escape(row.getStatus())).append(',')
                .append(escape(row.getProjectName())).append(',')
                .append(escape(row.getIterationName())).append(',')
                .append(escape(row.getOwner())).append(',')
                .append(row.getEstimatedHours()).append(',')
                .append(row.getActualHours()).append(',')
                .append(row.getDelayedTaskCount()).append(',')
                .append(escape(row.getPlannedEndTime()))
                .append('\n');
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] exportTaskSummary(Long requirementId, Long assigneeUserId, String status, String keyword, String format) {
        List<TaskSummaryVO> rows = taskWorkspaceService.listTasks(requirementId, assigneeUserId, status, keyword);
        if (isXlsx(format)) {
            List<List<?>> workbookRows = new ArrayList<>();
            for (TaskSummaryVO row : rows) {
                workbookRows.add(Arrays.asList(
                    row.getTaskId(),
                    safe(row.getRequirementTitle()),
                    safe(row.getProjectName()),
                    safe(row.getIterationName()),
                    safe(row.getTitle()),
                    safe(row.getTaskType()),
                    safe(row.getPhase()),
                    safe(row.getStatus()),
                    row.getPriority(),
                    safe(row.getAssignee()),
                    row.getEstimatedHours(),
                    row.getActualHours(),
                    safe(row.getPlannedStartTime()),
                    safe(row.getPlannedEndTime()),
                    Boolean.TRUE.equals(row.getOverdueFlag()) ? 1 : 0,
                    safe(row.getDelayReason())
                ));
            }
            return ExcelExportSupport.buildWorkbook("tasks", List.of(
                "taskId", "requirementTitle", "projectName", "iterationName", "title", "taskType",
                "phase", "status", "priority", "assignee", "estimatedHours", "actualHours",
                "plannedStartTime", "plannedEndTime", "overdueFlag", "delayReason"
            ), workbookRows);
        }

        StringBuilder csv = new StringBuilder();
        csv.append("taskId,requirementTitle,projectName,iterationName,title,taskType,phase,status,priority,assignee,estimatedHours,actualHours,plannedStartTime,plannedEndTime,overdueFlag,delayReason\n");
        for (TaskSummaryVO row : rows) {
            csv.append(row.getTaskId()).append(',')
                .append(escape(row.getRequirementTitle())).append(',')
                .append(escape(row.getProjectName())).append(',')
                .append(escape(row.getIterationName())).append(',')
                .append(escape(row.getTitle())).append(',')
                .append(escape(row.getTaskType())).append(',')
                .append(escape(row.getPhase())).append(',')
                .append(escape(row.getStatus())).append(',')
                .append(row.getPriority()).append(',')
                .append(escape(row.getAssignee())).append(',')
                .append(row.getEstimatedHours()).append(',')
                .append(row.getActualHours() == null ? "" : row.getActualHours()).append(',')
                .append(escape(row.getPlannedStartTime())).append(',')
                .append(escape(row.getPlannedEndTime())).append(',')
                .append(Boolean.TRUE.equals(row.getOverdueFlag()) ? 1 : 0).append(',')
                .append(escape(row.getDelayReason()))
                .append('\n');
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] exportBurndown(ScopeType scopeType, String format) {
        BurndownReportVO report = dashboardQueryService.getBurndown(scopeType);
        if (isXlsx(format)) {
            List<? extends List<?>> workbookRows = report.getRecords().stream()
                .map(row -> Arrays.asList(row.getDate(), row.getRemainingHours(), row.getCompletedHours(), row.getIdealRemainingHours()))
                .toList();
            return ExcelExportSupport.buildWorkbook("burndown", List.of(
                "date", "remainingHours", "completedHours", "idealRemainingHours"
            ), workbookRows);
        }

        StringBuilder csv = new StringBuilder();
        csv.append("date,remainingHours,completedHours,idealRemainingHours\n");
        for (BurndownPointVO row : report.getRecords()) {
            csv.append(escape(row.getDate())).append(',')
                .append(row.getRemainingHours()).append(',')
                .append(row.getCompletedHours()).append(',')
                .append(row.getIdealRemainingHours()).append('\n');
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] exportTeamLoad(ScopeType scopeType, String teamCode, String format) {
        TeamLoadSnapshotVO snapshot = dashboardQueryService.getTeamLoad(scopeType, teamCode);
        if (isXlsx(format)) {
            List<? extends List<?>> workbookRows = snapshot.getMembers().stream()
                .map(member -> Arrays.asList(
                    member.getName(),
                    member.getRole(),
                    member.getAverageLoad(),
                    member.getPeakLoad(),
                    member.getDailyLoads().toString()
                ))
                .toList();
            return ExcelExportSupport.buildWorkbook("team-load", List.of(
                "name", "role", "averageLoad", "peakLoad", "dailyLoads"
            ), workbookRows);
        }

        StringBuilder csv = new StringBuilder();
        csv.append("name,role,averageLoad,peakLoad,dailyLoads\n");
        for (TeamLoadMemberVO member : snapshot.getMembers()) {
            csv.append(escape(member.getName())).append(',')
                .append(escape(member.getRole())).append(',')
                .append(member.getAverageLoad()).append(',')
                .append(member.getPeakLoad()).append(',')
                .append(escape(member.getDailyLoads().toString()))
                .append('\n');
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private boolean isXlsx(String format) {
        return "xlsx".equalsIgnoreCase(format);
    }

    private Object safe(Object value) {
        return value == null ? "" : value;
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
