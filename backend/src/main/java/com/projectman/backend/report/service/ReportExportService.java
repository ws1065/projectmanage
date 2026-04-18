package com.projectman.backend.report.service;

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

    public byte[] exportRequirementSummary(String requirementType, String keyword) {
        List<RequirementSummaryVO> rows = managementQueryService.listRequirements(requirementType, keyword);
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

    public byte[] exportTaskSummary(Long requirementId, String status, String keyword) {
        List<TaskSummaryVO> rows = taskWorkspaceService.listTasks(requirementId, null, status, keyword);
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

    public byte[] exportBurndown(ScopeType scopeType) {
        BurndownReportVO report = dashboardQueryService.getBurndown(scopeType);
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

    public byte[] exportTeamLoad(ScopeType scopeType, String teamCode) {
        TeamLoadSnapshotVO snapshot = dashboardQueryService.getTeamLoad(scopeType, teamCode);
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

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
