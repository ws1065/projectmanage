package com.projectman.backend.report.service;

import com.projectman.backend.report.enums.ScopeType;
import com.projectman.backend.report.vo.AvailableMemberVO;
import com.projectman.backend.report.vo.BurndownPointVO;
import com.projectman.backend.report.vo.BurndownReportVO;
import com.projectman.backend.report.vo.FocusTaskVO;
import com.projectman.backend.report.vo.OverloadedMemberVO;
import com.projectman.backend.report.vo.PhaseEstimateVO;
import com.projectman.backend.report.vo.RequirementLifecycleItemVO;
import com.projectman.backend.report.vo.RequirementLifecycleVO;
import com.projectman.backend.report.vo.TeamLoadMemberVO;
import com.projectman.backend.report.vo.TeamLoadSnapshotVO;
import com.projectman.backend.task.service.TaskService;
import com.projectman.backend.task.vo.UserDailyLoadVO;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DashboardQueryService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MM-dd");
    private static final int FREE_THRESHOLD = 30;

    private final JdbcTemplate jdbcTemplate;
    private final TaskService taskService;

    public DashboardQueryService(JdbcTemplate jdbcTemplate, TaskService taskService) {
        this.jdbcTemplate = jdbcTemplate;
        this.taskService = taskService;
    }

    public BurndownReportVO getBurndown(ScopeType scopeType) {
        IterationContext iteration = findLatestIteration(scopeType);
        List<TaskRecord> taskRecords = loadIterationTasks(iteration.id());

        BigDecimal totalEstimated = taskRecords.stream()
            .map(TaskRecord::estimatedHours)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal consumed = taskRecords.stream()
            .map(this::resolveConsumedHours)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<LocalDate> workingDays = workingDaysBetween(iteration.startDate(), iteration.endDate());
        List<BurndownPointVO> points = new ArrayList<>();
        int totalWorkingDays = Math.max(workingDays.size(), 1);
        int idealDivisor = Math.max(totalWorkingDays - 1, 1);

        for (int index = 0; index < workingDays.size(); index++) {
            LocalDate day = workingDays.get(index);
            LocalDateTime dayEnd = day.atTime(23, 59, 59);
            BigDecimal completedByDay = taskRecords.stream()
                .filter(record -> record.actualEndTime() != null && !record.actualEndTime().isAfter(dayEnd))
                .map(this::resolveConsumedHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal remaining = totalEstimated.subtract(completedByDay).max(BigDecimal.ZERO);
            BigDecimal ideal = totalEstimated.multiply(BigDecimal.valueOf(Math.max(totalWorkingDays - index - 1L, 0)))
                .divide(BigDecimal.valueOf(idealDivisor), 2, RoundingMode.HALF_UP)
                .max(BigDecimal.ZERO);

            points.add(new BurndownPointVO()
                .setDate(day.format(DATE_FORMATTER))
                .setCompletedHours(toDouble(completedByDay))
                .setRemainingHours(toDouble(remaining))
                .setIdealRemainingHours(toDouble(ideal)));
        }

        List<PhaseEstimateVO> phaseSummaries = aggregatePhaseSummaries(iteration.id());
        int delayedTaskCount = countDelayedTasks(iteration.id());
        int completionRate = totalEstimated.compareTo(BigDecimal.ZERO) == 0 ? 0
            : consumed.multiply(BigDecimal.valueOf(100))
                .divide(totalEstimated, 0, RoundingMode.HALF_UP)
                .intValue();

        return new BurndownReportVO()
            .setIterationName(iteration.name())
            .setScopeType(scopeType.name())
            .setRemainingHours(toDouble(totalEstimated.subtract(consumed).max(BigDecimal.ZERO)))
            .setTotalEstimatedHours(toDouble(totalEstimated))
            .setConsumedHours(toDouble(consumed))
            .setCompletionRate(completionRate)
            .setDelayedTaskCount(delayedTaskCount)
            .setRiskSummary(buildRiskSummary(scopeType, delayedTaskCount, taskRecords))
            .setNextCheckpoint(buildNextCheckpoint(scopeType, iteration.endDate()))
            .setRecords(points)
            .setPhases(phaseSummaries);
    }

    public RequirementLifecycleVO getRequirementLifecycle(Long requirementId) {
        RequirementContext requirement = findRequirement(requirementId);
        int delayedTaskCount = jdbcTemplate.queryForObject("""
            SELECT COUNT(1)
            FROM task
            WHERE requirement_id = ?
              AND deleted = 0
              AND (overdue_flag = 1 OR (delay_reason IS NOT NULL AND delay_reason != ''))
            """, Integer.class, requirementId);
        Double bugFixHours = jdbcTemplate.queryForObject("""
            SELECT COALESCE(SUM(COALESCE(actual_hours, estimated_hours)), 0)
            FROM task
            WHERE requirement_id = ?
              AND deleted = 0
              AND task_type = 'BUG_FIX'
            """, Double.class, requirementId);

        List<FocusTaskVO> focusTasks = jdbcTemplate.query("""
            SELECT t.id,
                   t.title,
                   COALESCE(u.display_name, '未分配') AS owner_name,
                   t.status,
                   t.planned_end_time,
                   t.overdue_flag
            FROM task t
            LEFT JOIN user u ON u.id = t.assignee_user_id
            WHERE t.requirement_id = ?
              AND t.deleted = 0
              AND t.status != 'COMPLETED'
              AND t.status != 'CANCELLED'
            ORDER BY t.overdue_flag DESC, t.priority ASC, t.planned_end_time ASC
            LIMIT 3
            """, (rs, rowNum) -> new FocusTaskVO()
            .setId(String.valueOf(rs.getLong("id")))
            .setTitle(rs.getString("title"))
            .setOwner(rs.getString("owner_name"))
            .setStatus(toDisplayStatus(rs.getString("status"), rs.getInt("overdue_flag") == 1))
            .setEta(formatEta(rs.getString("planned_end_time")))
            .setRiskLevel(resolveRiskLevel(rs.getString("planned_end_time"), rs.getInt("overdue_flag") == 1)),
            requirementId);

        List<RequirementLifecycleItemVO> items = jdbcTemplate.query("""
            SELECT c.id,
                   c.created_at,
                   c.action_type,
                   c.comment_type,
                   c.content,
                   COALESCE(t.phase, r.current_phase, '未定义阶段') AS phase,
                   COALESCE(u.display_name, '系统') AS operator_name
            FROM comment_log c
            LEFT JOIN task t ON t.id = c.task_id
            LEFT JOIN requirement r ON r.id = c.requirement_id
            LEFT JOIN user u ON u.id = c.operator_user_id
            WHERE c.requirement_id = ?
            ORDER BY c.created_at DESC
            """, (rs, rowNum) -> mapLifecycleItem(rs.getLong("id"),
            rs.getString("created_at"),
            rs.getString("action_type"),
            rs.getString("comment_type"),
            rs.getString("content"),
            rs.getString("phase"),
            rs.getString("operator_name")), requirementId);

        return new RequirementLifecycleVO()
            .setRequirementId(requirement.id())
            .setTitle(requirement.title())
            .setType(requirement.requirementType())
            .setProjectName(requirement.projectName())
            .setIterationName(requirement.iterationName())
            .setOwner(requirement.ownerName())
            .setCurrentPhase(requirement.currentPhase())
            .setStatus(toDisplayStatus(requirement.status(), delayedTaskCount > 0))
            .setEstimatedHours(toDouble(requirement.estimatedHours()))
            .setActualHours(toDouble(requirement.actualHours()))
            .setDelayedTaskCount(delayedTaskCount)
            .setBugFixHours(bugFixHours == null ? 0 : bugFixHours)
            .setAcceptanceTarget(buildAcceptanceTarget(requirement))
            .setFocusTasks(focusTasks)
            .setItems(items);
    }

    public TeamLoadSnapshotVO getTeamLoad(ScopeType scopeType, String teamCode) {
        TeamContext team = findTeam(teamCode);
        IterationContext iteration = findLatestIteration(scopeType);
        List<LocalDate> workingDays = workingDaysBetween(iteration.startDate(), iteration.endDate());
        Set<Long> teamUserIds = loadTeamUsers(team.id()).stream()
            .map(TeamMemberContext::id)
            .collect(Collectors.toSet());

        List<UserDailyLoadVO> rawLoads = taskService.calculateDailyLoad(iteration.startDate(), iteration.endDate()).stream()
            .filter(item -> teamUserIds.contains(item.getUserId()))
            .filter(item -> workingDays.contains(item.getDate()))
            .toList();

        Map<Long, List<UserDailyLoadVO>> loadByUser = rawLoads.stream().collect(Collectors.groupingBy(
            UserDailyLoadVO::getUserId,
            LinkedHashMap::new,
            Collectors.toList()
        ));

        List<TeamLoadMemberVO> members = new ArrayList<>();
        for (TeamMemberContext member : loadTeamUsers(team.id())) {
            List<UserDailyLoadVO> userLoads = loadByUser.getOrDefault(member.id(), List.of());
            Map<LocalDate, Integer> dailyPercent = new LinkedHashMap<>();
            for (LocalDate date : workingDays) {
                int percent = userLoads.stream()
                    .filter(item -> Objects.equals(item.getDate(), date))
                    .findFirst()
                    .map(item -> item.getLoadPercent().setScale(0, RoundingMode.HALF_UP).intValue())
                    .orElse(0);
                dailyPercent.put(date, percent);
            }

            int averageLoad = dailyPercent.values().stream().mapToInt(Integer::intValue).sum() / Math.max(dailyPercent.size(), 1);
            int peakLoad = dailyPercent.values().stream().mapToInt(Integer::intValue).max().orElse(0);

            members.add(new TeamLoadMemberVO()
                .setId(member.id())
                .setName(member.name())
                .setRole(member.role())
                .setProjects(loadMemberProjects(member.id(), iteration.startDate(), iteration.endDate()))
                .setAverageLoad(averageLoad)
                .setPeakLoad(peakLoad)
                .setDailyLoads(new ArrayList<>(dailyPercent.values())));
        }

        int averageLoad = members.stream().mapToInt(TeamLoadMemberVO::getAverageLoad).sum() / Math.max(members.size(), 1);
        int peakLoad = members.stream().mapToInt(TeamLoadMemberVO::getPeakLoad).max().orElse(0);
        List<TeamLoadMemberVO> overloadedMembers = members.stream()
            .filter(member -> member.getPeakLoad() > 100)
            .sorted(Comparator.comparingInt(TeamLoadMemberVO::getPeakLoad).reversed())
            .toList();
        List<TeamLoadMemberVO> freeMembers = members.stream()
            .filter(member -> member.getAverageLoad() < FREE_THRESHOLD)
            .sorted(Comparator.comparingInt(TeamLoadMemberVO::getAverageLoad))
            .toList();

        List<String> calendar = workingDays.stream().map(day -> day.format(DATE_FORMATTER)).toList();

        return new TeamLoadSnapshotVO()
            .setTeamCode(team.code())
            .setTeamName(team.name())
            .setMonthLabel(iteration.startDate().getYear() + " 年 " + iteration.startDate().getMonthValue() + " 月")
            .setAverageLoad(averageLoad)
            .setPeakLoad(peakLoad)
            .setFreeThreshold(FREE_THRESHOLD)
            .setCalendar(calendar)
            .setMembers(members)
            .setInsights(buildInsights(scopeType, overloadedMembers, freeMembers))
            .setFreeMembers(freeMembers.stream().map(member -> new AvailableMemberVO()
                .setName(member.getName())
                .setRole(member.getRole())
                .setAvailability("未来 " + calendar.size() + " 个工作日平均负载 " + member.getAverageLoad() + "%")).toList())
            .setOverloadedMembers(overloadedMembers.stream().map(member -> new OverloadedMemberVO()
                .setName(member.getName())
                .setRole(member.getRole())
                .setPeakLoad(member.getPeakLoad())
                .setReason("存在跨需求重叠任务")).toList());
    }

    private IterationContext findLatestIteration(ScopeType scopeType) {
        try {
            return jdbcTemplate.queryForObject("""
                SELECT i.id,
                       i.iteration_name,
                       i.planned_start_date,
                       i.planned_end_date
                FROM iteration i
                WHERE i.deleted = 0
                  AND i.iteration_type = ?
                ORDER BY i.planned_end_date DESC
                LIMIT 1
                """, (rs, rowNum) -> new IterationContext(
                rs.getLong("id"),
                rs.getString("iteration_name"),
                LocalDate.parse(rs.getString("planned_start_date")),
                LocalDate.parse(rs.getString("planned_end_date"))
            ), scopeType.name());
        } catch (EmptyResultDataAccessException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "未找到对应的周期数据");
        }
    }

    private RequirementContext findRequirement(Long requirementId) {
        try {
            return jdbcTemplate.queryForObject("""
                SELECT r.id,
                       r.title,
                       r.requirement_type,
                       r.current_phase,
                       r.status,
                       r.estimated_hours,
                       r.actual_hours,
                       r.planned_end_time,
                       p.project_name,
                       i.iteration_name,
                       COALESCE(u.display_name, '未分配') AS owner_name
                FROM requirement r
                JOIN project p ON p.id = r.project_id
                JOIN iteration i ON i.id = r.iteration_id
                LEFT JOIN user u ON u.id = r.owner_user_id
                WHERE r.id = ?
                  AND r.deleted = 0
                """, (rs, rowNum) -> new RequirementContext(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("requirement_type"),
                rs.getString("current_phase"),
                rs.getString("status"),
                BigDecimal.valueOf(rs.getDouble("estimated_hours")),
                BigDecimal.valueOf(rs.getDouble("actual_hours")),
                parseDateTime(rs.getString("planned_end_time")),
                rs.getString("project_name"),
                rs.getString("iteration_name"),
                rs.getString("owner_name")
            ), requirementId);
        } catch (EmptyResultDataAccessException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "需求不存在");
        }
    }

    private TeamContext findTeam(String teamCode) {
        try {
            return jdbcTemplate.queryForObject("""
                SELECT id, team_code, team_name
                FROM team
                WHERE team_code = ?
                  AND deleted = 0
                """, (rs, rowNum) -> new TeamContext(rs.getLong("id"), rs.getString("team_code"), rs.getString("team_name")), teamCode);
        } catch (EmptyResultDataAccessException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "团队不存在");
        }
    }

    private List<TaskRecord> loadIterationTasks(Long iterationId) {
        return jdbcTemplate.query("""
            SELECT t.id,
                   t.title,
                   t.phase,
                   t.status,
                   COALESCE(u.display_name, '未分配') AS owner_name,
                   t.estimated_hours,
                   t.actual_hours,
                   t.actual_end_time,
                   t.overdue_flag,
                   t.delay_reason
            FROM task t
            LEFT JOIN user u ON u.id = t.assignee_user_id
            WHERE t.iteration_id = ?
              AND t.deleted = 0
            ORDER BY t.planned_start_time ASC
            """, (rs, rowNum) -> new TaskRecord(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getString("phase"),
            rs.getString("status"),
            rs.getString("owner_name"),
            BigDecimal.valueOf(rs.getDouble("estimated_hours")),
            rs.getObject("actual_hours") == null ? null : BigDecimal.valueOf(rs.getDouble("actual_hours")),
            parseDateTime(rs.getString("actual_end_time")),
            rs.getInt("overdue_flag") == 1,
            rs.getString("delay_reason")
        ), iterationId);
    }

    private List<PhaseEstimateVO> aggregatePhaseSummaries(Long iterationId) {
        return jdbcTemplate.query("""
            SELECT t.phase,
                   COALESCE(u.display_name, '未分配') AS owner_name,
                   SUM(t.estimated_hours) AS total_hours
            FROM task t
            LEFT JOIN user u ON u.id = t.assignee_user_id
            WHERE t.iteration_id = ?
              AND t.deleted = 0
            GROUP BY t.phase, u.display_name
            ORDER BY total_hours DESC
            LIMIT 6
            """, (rs, rowNum) -> new PhaseEstimateVO()
            .setPhase(rs.getString("phase"))
            .setOwner(rs.getString("owner_name"))
            .setEstimatedHours(rs.getDouble("total_hours")), iterationId);
    }

    private int countDelayedTasks(Long iterationId) {
        Integer count = jdbcTemplate.queryForObject("""
            SELECT COUNT(1)
            FROM task
            WHERE iteration_id = ?
              AND deleted = 0
              AND (overdue_flag = 1 OR (delay_reason IS NOT NULL AND delay_reason != ''))
            """, Integer.class, iterationId);
        return count == null ? 0 : count;
    }

    private String buildRiskSummary(ScopeType scopeType, int delayedTaskCount, List<TaskRecord> taskRecords) {
        if (delayedTaskCount == 0) {
            return scopeType == ScopeType.ITERATION
                ? "当前无延期任务，交付节奏稳定，可继续推进发布前验收。"
                : "当前无延期任务，研究结论沉淀窗口充足。";
        }
        List<String> riskyTitles = taskRecords.stream()
            .filter(record -> record.overdue() || isNotBlank(record.delayReason()))
            .map(TaskRecord::title)
            .limit(2)
            .toList();
        String joinedTitles = String.join("、", riskyTitles);
        return scopeType == ScopeType.ITERATION
            ? "延期主要集中在 " + joinedTitles + "，建议优先释放关键路径上的开发和验证阻塞。"
            : "风险主要集中在 " + joinedTitles + "，建议优先完成实验样本补跑与结论校准。";
    }

    private String buildNextCheckpoint(ScopeType scopeType, LocalDate endDate) {
        return endDate.format(DateTimeFormatter.ofPattern("MM-dd")) +
            (scopeType == ScopeType.ITERATION ? " 18:00 / 发布窗口冻结" : " 18:00 / 输出结论评审");
    }

    private String buildAcceptanceTarget(RequirementContext requirement) {
        if (requirement.plannedEndTime() == null) {
            return "待补充验收目标";
        }
        String label = requirement.requirementType().equalsIgnoreCase("RESEARCH") ? "输出研究结论与推荐方案" : "完成需求验收并进入发布";
        return requirement.plannedEndTime().format(DateTimeFormatter.ofPattern("MM-dd HH:mm")) + " " + label;
    }

    private RequirementLifecycleItemVO mapLifecycleItem(Long id,
                                                        String occurredAt,
                                                        String actionType,
                                                        String commentType,
                                                        String content,
                                                        String phase,
                                                        String operatorName) {
        return new RequirementLifecycleItemVO()
            .setId(String.valueOf(id))
            .setOccurredAt(occurredAt)
            .setTitle(resolveActionTitle(actionType))
            .setPhase(phase)
            .setType(resolveLifecycleType(actionType, commentType))
            .setOperator(operatorName)
            .setStatus(resolveActionStatus(actionType))
            .setDescription(content);
    }

    private String resolveActionTitle(String actionType) {
        return switch (actionType) {
            case "CREATED" -> "需求创建";
            case "TASK_SPLIT" -> "任务拆分完成";
            case "REVIEW_PASSED" -> "评审通过";
            case "COMMENT" -> "评论";
            case "OVERDUE" -> "延期说明";
            case "COMPLETE" -> "任务完成";
            case "IN_PROGRESS" -> "执行中";
            default -> actionType;
        };
    }

    private String resolveActionStatus(String actionType) {
        return switch (actionType) {
            case "CREATED" -> "已创建";
            case "TASK_SPLIT" -> "已拆分";
            case "REVIEW_PASSED" -> "通过";
            case "OVERDUE" -> "已延期";
            case "IN_PROGRESS" -> "进行中";
            case "COMPLETE" -> "已完成";
            default -> "已记录";
        };
    }

    private String resolveLifecycleType(String actionType, String commentType) {
        if ("REVIEW".equalsIgnoreCase(commentType) || actionType.contains("REVIEW")) {
            return "REVIEW";
        }
        if ("COMMENT".equalsIgnoreCase(commentType)) {
            return "COMMENT";
        }
        return "SYSTEM";
    }

    private String resolveRiskLevel(String plannedEndTime, boolean overdue) {
        if (overdue) {
            return "HIGH";
        }
        LocalDateTime endTime = parseDateTime(plannedEndTime);
        if (endTime == null) {
            return "LOW";
        }
        LocalDate deadline = endTime.toLocalDate();
        LocalDate today = LocalDate.now();
        if (!deadline.isAfter(today.plusDays(1))) {
            return "MEDIUM";
        }
        return "LOW";
    }

    private String formatEta(String plannedEndTime) {
        LocalDateTime endTime = parseDateTime(plannedEndTime);
        if (endTime == null) {
            return "待排期";
        }
        return endTime.format(DateTimeFormatter.ofPattern("MM-dd HH:mm"));
    }

    private List<TeamMemberContext> loadTeamUsers(Long teamId) {
        return jdbcTemplate.query("""
            SELECT u.id,
                   u.display_name,
                   COALESCE(group_concat(DISTINCT r.role_name), '成员') AS role_names
            FROM user_team ut
            JOIN user u ON u.id = ut.user_id
            LEFT JOIN user_role ur ON ur.user_id = u.id AND (ur.team_id = ut.team_id OR ur.team_id IS NULL)
            LEFT JOIN role r ON r.id = ur.role_id
            WHERE ut.team_id = ?
              AND u.deleted = 0
              AND u.enabled = 1
            GROUP BY u.id, u.display_name
            ORDER BY u.id
            """, (rs, rowNum) -> new TeamMemberContext(
            rs.getLong("id"),
            rs.getString("display_name"),
            rs.getString("role_names").replace(",", " / ")
        ), teamId);
    }

    private List<String> loadMemberProjects(Long userId, LocalDate startDate, LocalDate endDate) {
        return jdbcTemplate.query("""
            SELECT DISTINCT p.project_name
            FROM task t
            JOIN project p ON p.id = t.project_id
            WHERE t.assignee_user_id = ?
              AND t.deleted = 0
              AND COALESCE(t.actual_end_time, t.planned_end_time) >= ?
              AND COALESCE(t.actual_start_time, t.planned_start_time) <= ?
            ORDER BY p.project_name
            """, (rs, rowNum) -> rs.getString("project_name"),
            userId,
            startDate.atStartOfDay().format(DATE_TIME_FORMATTER),
            endDate.atTime(23, 59, 59).format(DATE_TIME_FORMATTER));
    }

    private List<String> buildInsights(ScopeType scopeType, List<TeamLoadMemberVO> overloadedMembers, List<TeamLoadMemberVO> freeMembers) {
        List<String> insights = new ArrayList<>();
        if (!overloadedMembers.isEmpty()) {
            TeamLoadMemberVO peakMember = overloadedMembers.get(0);
            insights.add(peakMember.getName() + " 在当前范围达到 " + peakMember.getPeakLoad()
                + "% 负载，建议优先拆掉跨需求重叠任务。");
        } else {
            insights.add("当前范围内没有超负荷成员，团队负载整体可控。");
        }

        if (!freeMembers.isEmpty()) {
            TeamLoadMemberVO freeMember = freeMembers.get(0);
            insights.add(freeMember.getName() + " 未来工作日平均负载仅 " + freeMember.getAverageLoad()
                + "%，适合承接" + (scopeType == ScopeType.ITERATION ? "下一迭代前置工作" : "新的研究 spike") + "。");
        } else {
            insights.add("当前团队暂无明显空闲成员，新增任务需要调配现有排期。");
        }
        return insights;
    }

    private BigDecimal resolveConsumedHours(TaskRecord taskRecord) {
        if ("COMPLETED".equalsIgnoreCase(taskRecord.status()) && taskRecord.actualHours() != null) {
            return taskRecord.actualHours();
        }
        if ("COMPLETED".equalsIgnoreCase(taskRecord.status())) {
            return taskRecord.estimatedHours();
        }
        return taskRecord.actualHours() != null ? taskRecord.actualHours() : BigDecimal.ZERO;
    }

    private List<LocalDate> workingDaysBetween(LocalDate startDate, LocalDate endDate) {
        List<LocalDate> workingDays = new ArrayList<>();
        LocalDate cursor = startDate;
        while (!cursor.isAfter(endDate)) {
            if (cursor.getDayOfWeek() != DayOfWeek.SATURDAY && cursor.getDayOfWeek() != DayOfWeek.SUNDAY) {
                workingDays.add(cursor);
            }
            cursor = cursor.plusDays(1);
        }
        return workingDays;
    }

    private LocalDateTime parseDateTime(String value) {
        if (!isNotBlank(value)) {
            return null;
        }
        try {
            return LocalDateTime.parse(value, DATE_TIME_FORMATTER);
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    private boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private double toDouble(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private String toDisplayStatus(String status, boolean delayed) {
        if (delayed && !"已延期".equals(status)) {
            return "已延期";
        }
        return switch (status) {
            case "TODO" -> "待开始";
            case "IN_PROGRESS" -> "进行中";
            case "COMPLETED" -> "已完成";
            case "CREATED" -> "已创建";
            default -> status;
        };
    }

    private record IterationContext(Long id, String name, LocalDate startDate, LocalDate endDate) {
    }

    private record RequirementContext(Long id,
                                      String title,
                                      String requirementType,
                                      String currentPhase,
                                      String status,
                                      BigDecimal estimatedHours,
                                      BigDecimal actualHours,
                                      LocalDateTime plannedEndTime,
                                      String projectName,
                                      String iterationName,
                                      String ownerName) {
    }

    private record TeamContext(Long id, String code, String name) {
    }

    private record TeamMemberContext(Long id, String name, String role) {
    }

    private record TaskRecord(Long id,
                              String title,
                              String phase,
                              String status,
                              String ownerName,
                              BigDecimal estimatedHours,
                              BigDecimal actualHours,
                              LocalDateTime actualEndTime,
                              boolean overdue,
                              String delayReason) {
    }
}
