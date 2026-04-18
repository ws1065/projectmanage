package com.projectman.backend.task.service.impl;

import com.projectman.backend.comment.entity.CommentLog;
import com.projectman.backend.comment.mapper.CommentLogMapper;
import com.projectman.backend.management.vo.MutationResultVO;
import com.projectman.backend.session.service.PermissionService;
import com.projectman.backend.task.dto.TaskUpsertRequest;
import com.projectman.backend.task.service.TaskWorkspaceService;
import com.projectman.backend.task.vo.TaskSummaryVO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class TaskWorkspaceServiceImpl implements TaskWorkspaceService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final JdbcTemplate jdbcTemplate;
    private final PermissionService permissionService;
    private final CommentLogMapper commentLogMapper;

    public TaskWorkspaceServiceImpl(JdbcTemplate jdbcTemplate,
                                    PermissionService permissionService,
                                    CommentLogMapper commentLogMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.permissionService = permissionService;
        this.commentLogMapper = commentLogMapper;
    }

    @Override
    public List<TaskSummaryVO> listTasks(Long requirementId, Long assigneeUserId, String status, String keyword) {
        StringBuilder sql = new StringBuilder("""
            SELECT t.id,
                   t.requirement_id,
                   r.title AS requirement_title,
                   p.project_name,
                   i.iteration_name,
                   t.title,
                   t.task_type,
                   t.phase,
                   t.status,
                   t.priority,
                   COALESCE(u.display_name, '未分配') AS assignee_name,
                   t.estimated_hours,
                   t.actual_hours,
                   t.planned_start_time,
                   t.planned_end_time,
                   t.actual_start_time,
                   t.actual_end_time,
                   t.overdue_flag,
                   t.delay_reason
            FROM task t
            JOIN requirement r ON r.id = t.requirement_id
            JOIN project p ON p.id = t.project_id
            JOIN iteration i ON i.id = t.iteration_id
            LEFT JOIN user u ON u.id = t.assignee_user_id
            WHERE t.deleted = 0
            """);
        List<Object> args = new ArrayList<>();
        if (requirementId != null) {
            sql.append(" AND t.requirement_id = ? ");
            args.add(requirementId);
        }
        if (assigneeUserId != null) {
            sql.append(" AND t.assignee_user_id = ? ");
            args.add(assigneeUserId);
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND t.status = ? ");
            args.add(status.trim().toUpperCase());
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (t.title LIKE ? OR r.title LIKE ?) ");
            String pattern = "%" + keyword.trim() + "%";
            args.add(pattern);
            args.add(pattern);
        }
        sql.append(" ORDER BY t.updated_at DESC, t.id DESC ");

        return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> new TaskSummaryVO()
            .setTaskId(rs.getLong("id"))
            .setRequirementId(rs.getLong("requirement_id"))
            .setRequirementTitle(rs.getString("requirement_title"))
            .setProjectName(rs.getString("project_name"))
            .setIterationName(rs.getString("iteration_name"))
            .setTitle(rs.getString("title"))
            .setTaskType(rs.getString("task_type"))
            .setPhase(rs.getString("phase"))
            .setStatus(rs.getString("status"))
            .setPriority(rs.getInt("priority"))
            .setAssignee(rs.getString("assignee_name"))
            .setEstimatedHours(rs.getDouble("estimated_hours"))
            .setActualHours(resolveDouble(rs.getObject("actual_hours")))
            .setPlannedStartTime(rs.getString("planned_start_time"))
            .setPlannedEndTime(rs.getString("planned_end_time"))
            .setActualStartTime(rs.getString("actual_start_time"))
            .setActualEndTime(rs.getString("actual_end_time"))
            .setOverdueFlag(rs.getInt("overdue_flag") == 1)
            .setDelayReason(rs.getString("delay_reason")), args.toArray());
    }

    @Override
    public MutationResultVO saveTask(Long actorId, TaskUpsertRequest request) {
        permissionService.assertPermission(actorId, "MANAGE_TASKS");
        validateTask(request);
        RequirementContext requirement = findRequirementContext(request.getRequirementId());
        if (request.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                var statement = connection.prepareStatement("""
                    INSERT INTO task (
                        requirement_id, parent_task_id, project_id, iteration_id, title, description, task_type, phase, status,
                        priority, assignee_user_id, reporter_user_id, reviewer_user_id, estimated_hours, actual_hours,
                        planned_start_time, planned_end_time, actual_start_time, actual_end_time, overdue_flag, delay_reason,
                        source_system, external_id, deleted, created_at, updated_at
                    ) VALUES (?, NULL, ?, ?, ?, ?, ?, ?, 'TODO', ?, ?, ?, ?, ?, NULL, ?, ?, NULL, NULL, 0, NULL, NULL, NULL, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                    """, new String[]{"id"});
                statement.setLong(1, request.getRequirementId());
                statement.setLong(2, requirement.projectId());
                statement.setLong(3, requirement.iterationId());
                statement.setString(4, request.getTitle().trim());
                statement.setString(5, blankToNull(request.getDescription()));
                statement.setString(6, request.getTaskType().trim().toUpperCase());
                statement.setString(7, request.getPhase().trim());
                statement.setInt(8, request.getPriority());
                statement.setLong(9, request.getAssigneeUserId());
                statement.setLong(10, permissionService.resolveActorId(actorId));
                statement.setObject(11, request.getReviewerUserId());
                statement.setBigDecimal(12, request.getEstimatedHours());
                statement.setString(13, request.getPlannedStartTime().trim());
                statement.setString(14, request.getPlannedEndTime().trim());
                return statement;
            }, keyHolder);
            long taskId = keyHolder.getKey().longValue();
            appendTaskLog(taskId, request.getRequirementId(), actorId, "CREATE", "任务已创建");
            refreshRequirementEstimate(request.getRequirementId());
            return new MutationResultVO()
                .setId(taskId)
                .setEntityType("TASK")
                .setMessage("任务已创建");
        }

        jdbcTemplate.update("""
            UPDATE task
            SET title = ?,
                description = ?,
                task_type = ?,
                phase = ?,
                priority = ?,
                assignee_user_id = ?,
                reviewer_user_id = ?,
                estimated_hours = ?,
                planned_start_time = ?,
                planned_end_time = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """,
            request.getTitle().trim(),
            blankToNull(request.getDescription()),
            request.getTaskType().trim().toUpperCase(),
            request.getPhase().trim(),
            request.getPriority(),
            request.getAssigneeUserId(),
            request.getReviewerUserId(),
            request.getEstimatedHours(),
            request.getPlannedStartTime().trim(),
            request.getPlannedEndTime().trim(),
            request.getId());
        appendTaskLog(request.getId(), request.getRequirementId(), actorId, "UPDATE", "任务已更新");
        refreshRequirementEstimate(request.getRequirementId());
        return new MutationResultVO()
            .setId(request.getId())
            .setEntityType("TASK")
            .setMessage("任务已更新");
    }

    private RequirementContext findRequirementContext(Long requirementId) {
        return jdbcTemplate.queryForObject("""
            SELECT id, project_id, iteration_id
            FROM requirement
            WHERE id = ?
              AND deleted = 0
            """, (rs, rowNum) -> new RequirementContext(
            rs.getLong("id"),
            rs.getLong("project_id"),
            rs.getLong("iteration_id")
        ), requirementId);
    }

    private void appendTaskLog(Long taskId, Long requirementId, Long actorId, String actionType, String content) {
        CommentLog log = new CommentLog()
            .setEntityType("TASK")
            .setEntityId(taskId)
            .setRequirementId(requirementId)
            .setTaskId(taskId)
            .setActionType(actionType)
            .setCommentType("SYSTEM")
            .setOperatorUserId(permissionService.resolveActorId(actorId))
            .setContent(content)
            .setCreatedAt(LocalDateTime.now());
        commentLogMapper.insert(log);
    }

    private void refreshRequirementEstimate(Long requirementId) {
        Double total = jdbcTemplate.queryForObject("""
            SELECT COALESCE(SUM(estimated_hours), 0)
            FROM task
            WHERE requirement_id = ?
              AND deleted = 0
            """, Double.class, requirementId);
        jdbcTemplate.update("""
            UPDATE requirement
            SET estimated_hours = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """, total == null ? 0D : total, requirementId);
    }

    private void validateTask(TaskUpsertRequest request) {
        if (request == null || request.getRequirementId() == null || isBlank(request.getTitle()) || isBlank(request.getTaskType())
            || isBlank(request.getPhase()) || request.getPriority() == null || request.getAssigneeUserId() == null
            || request.getEstimatedHours() == null || isBlank(request.getPlannedStartTime()) || isBlank(request.getPlannedEndTime())) {
            throw new IllegalArgumentException("任务信息不完整");
        }
        LocalDateTime start = parseDateTime(request.getPlannedStartTime());
        LocalDateTime end = parseDateTime(request.getPlannedEndTime());
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("计划结束时间不能早于开始时间");
        }
    }

    private LocalDateTime parseDateTime(String value) {
        return LocalDateTime.parse(value.trim(), DATE_TIME_FORMATTER);
    }

    private String blankToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private Double resolveDouble(Object value) {
        return value == null ? null : ((Number) value).doubleValue();
    }

    private record RequirementContext(Long requirementId, Long projectId, Long iterationId) {
    }
}
