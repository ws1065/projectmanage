package com.projectman.backend.management.service;

import com.projectman.backend.management.dto.IterationUpsertRequest;
import com.projectman.backend.management.dto.ProjectUpsertRequest;
import com.projectman.backend.management.dto.RequirementUpsertRequest;
import com.projectman.backend.management.dto.TeamUpsertRequest;
import com.projectman.backend.management.vo.MutationResultVO;
import com.projectman.backend.session.service.PermissionService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class ManagementMutationService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final JdbcTemplate jdbcTemplate;
    private final PermissionService permissionService;

    public ManagementMutationService(JdbcTemplate jdbcTemplate, PermissionService permissionService) {
        this.jdbcTemplate = jdbcTemplate;
        this.permissionService = permissionService;
    }

    public MutationResultVO saveTeam(Long actorId, TeamUpsertRequest request) {
        permissionService.assertPermission(actorId, "MANAGE_TEAMS");
        validateTeam(request);
        if (request.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                var statement = connection.prepareStatement("""
                    INSERT INTO team (team_code, team_name, description, deleted, created_at, updated_at)
                    VALUES (?, ?, ?, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                    """, new String[]{"id"});
                statement.setString(1, request.getTeamCode().trim());
                statement.setString(2, request.getTeamName().trim());
                statement.setString(3, blankToNull(request.getDescription()));
                return statement;
            }, keyHolder);
            return new MutationResultVO()
                .setId(keyHolder.getKey().longValue())
                .setEntityType("TEAM")
                .setMessage("团队已创建");
        }

        jdbcTemplate.update("""
            UPDATE team
            SET team_code = ?,
                team_name = ?,
                description = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """, request.getTeamCode().trim(), request.getTeamName().trim(), blankToNull(request.getDescription()), request.getId());
        return new MutationResultVO()
            .setId(request.getId())
            .setEntityType("TEAM")
            .setMessage("团队已更新");
    }

    public MutationResultVO saveProject(Long actorId, ProjectUpsertRequest request) {
        permissionService.assertPermission(actorId, "MANAGE_PROJECTS");
        validateProject(request);
        if (request.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                var statement = connection.prepareStatement("""
                    INSERT INTO project (
                        project_code, project_name, team_id, owner_user_id, project_type, status,
                        description, planned_start_date, planned_end_date, actual_start_date, actual_end_date,
                        deleted, created_at, updated_at
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NULL, NULL, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                    """, new String[]{"id"});
                statement.setString(1, request.getProjectCode().trim());
                statement.setString(2, request.getProjectName().trim());
                statement.setObject(3, request.getTeamId());
                statement.setObject(4, request.getOwnerUserId());
                statement.setString(5, request.getProjectType().trim().toUpperCase());
                statement.setString(6, request.getStatus().trim().toUpperCase());
                statement.setString(7, blankToNull(request.getDescription()));
                statement.setString(8, request.getPlannedStartDate().trim());
                statement.setString(9, request.getPlannedEndDate().trim());
                return statement;
            }, keyHolder);
            return new MutationResultVO()
                .setId(keyHolder.getKey().longValue())
                .setEntityType("PROJECT")
                .setMessage("项目已创建");
        }

        jdbcTemplate.update("""
            UPDATE project
            SET project_code = ?,
                project_name = ?,
                team_id = ?,
                owner_user_id = ?,
                project_type = ?,
                status = ?,
                description = ?,
                planned_start_date = ?,
                planned_end_date = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """,
            request.getProjectCode().trim(),
            request.getProjectName().trim(),
            request.getTeamId(),
            request.getOwnerUserId(),
            request.getProjectType().trim().toUpperCase(),
            request.getStatus().trim().toUpperCase(),
            blankToNull(request.getDescription()),
            request.getPlannedStartDate().trim(),
            request.getPlannedEndDate().trim(),
            request.getId());
        return new MutationResultVO()
            .setId(request.getId())
            .setEntityType("PROJECT")
            .setMessage("项目已更新");
    }

    public MutationResultVO saveIteration(Long actorId, IterationUpsertRequest request) {
        permissionService.assertPermission(actorId, "MANAGE_ITERATIONS");
        validateIteration(request);
        if (request.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                var statement = connection.prepareStatement("""
                    INSERT INTO iteration (
                        project_id, iteration_code, iteration_name, iteration_type, status, owner_user_id,
                        planned_start_date, planned_end_date, actual_start_date, actual_end_date, delay_reason,
                        description, deleted, created_at, updated_at
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, NULL, NULL, NULL, ?, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                    """, new String[]{"id"});
                statement.setLong(1, request.getProjectId());
                statement.setString(2, request.getIterationCode().trim());
                statement.setString(3, request.getIterationName().trim());
                statement.setString(4, request.getIterationType().trim().toUpperCase());
                statement.setString(5, request.getStatus().trim().toUpperCase());
                statement.setObject(6, request.getOwnerUserId());
                statement.setString(7, request.getPlannedStartDate().trim());
                statement.setString(8, request.getPlannedEndDate().trim());
                statement.setString(9, blankToNull(request.getDescription()));
                return statement;
            }, keyHolder);
            return new MutationResultVO()
                .setId(keyHolder.getKey().longValue())
                .setEntityType("ITERATION")
                .setMessage("周期已创建");
        }

        jdbcTemplate.update("""
            UPDATE iteration
            SET project_id = ?,
                iteration_code = ?,
                iteration_name = ?,
                iteration_type = ?,
                status = ?,
                owner_user_id = ?,
                planned_start_date = ?,
                planned_end_date = ?,
                description = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """,
            request.getProjectId(),
            request.getIterationCode().trim(),
            request.getIterationName().trim(),
            request.getIterationType().trim().toUpperCase(),
            request.getStatus().trim().toUpperCase(),
            request.getOwnerUserId(),
            request.getPlannedStartDate().trim(),
            request.getPlannedEndDate().trim(),
            blankToNull(request.getDescription()),
            request.getId());
        return new MutationResultVO()
            .setId(request.getId())
            .setEntityType("ITERATION")
            .setMessage("周期已更新");
    }

    public MutationResultVO saveRequirement(Long actorId, RequirementUpsertRequest request) {
        permissionService.assertPermission(actorId, "MANAGE_REQUIREMENTS");
        validateRequirement(request);
        long effectiveActorId = permissionService.resolveActorId(actorId);
        String workflowType = "RESEARCH".equalsIgnoreCase(request.getRequirementType()) ? "RESEARCH" : "ITERATION";
        if (request.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                var statement = connection.prepareStatement("""
                    INSERT INTO requirement (
                        requirement_no, project_id, iteration_id, requirement_type, workflow_type, title, description,
                        proposer_user_id, owner_user_id, current_phase, status, priority, estimated_hours, actual_hours,
                        planned_start_time, planned_end_time, actual_start_time, actual_end_time, acceptance_result,
                        deleted, created_at, updated_at
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, 0, ?, ?, NULL, NULL, NULL, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                    """, new String[]{"id"});
                statement.setString(1, "REQ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                statement.setLong(2, request.getProjectId());
                statement.setLong(3, request.getIterationId());
                statement.setString(4, request.getRequirementType().trim().toUpperCase());
                statement.setString(5, workflowType);
                statement.setString(6, request.getTitle().trim());
                statement.setString(7, blankToNull(request.getDescription()));
                statement.setLong(8, effectiveActorId);
                statement.setObject(9, request.getOwnerUserId());
                statement.setString(10, request.getCurrentPhase().trim());
                statement.setString(11, request.getStatus().trim().toUpperCase());
                statement.setInt(12, request.getPriority());
                statement.setString(13, request.getPlannedStartTime().trim());
                statement.setString(14, request.getPlannedEndTime().trim());
                return statement;
            }, keyHolder);
            return new MutationResultVO()
                .setId(keyHolder.getKey().longValue())
                .setEntityType("REQUIREMENT")
                .setMessage("需求已创建");
        }

        jdbcTemplate.update("""
            UPDATE requirement
            SET project_id = ?,
                iteration_id = ?,
                requirement_type = ?,
                workflow_type = ?,
                title = ?,
                description = ?,
                owner_user_id = ?,
                current_phase = ?,
                status = ?,
                priority = ?,
                planned_start_time = ?,
                planned_end_time = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """,
            request.getProjectId(),
            request.getIterationId(),
            request.getRequirementType().trim().toUpperCase(),
            workflowType,
            request.getTitle().trim(),
            blankToNull(request.getDescription()),
            request.getOwnerUserId(),
            request.getCurrentPhase().trim(),
            request.getStatus().trim().toUpperCase(),
            request.getPriority(),
            request.getPlannedStartTime().trim(),
            request.getPlannedEndTime().trim(),
            request.getId());
        return new MutationResultVO()
            .setId(request.getId())
            .setEntityType("REQUIREMENT")
            .setMessage("需求已更新");
    }

    private void validateTeam(TeamUpsertRequest request) {
        if (request == null || isBlank(request.getTeamCode()) || isBlank(request.getTeamName())) {
            throw new IllegalArgumentException("团队编码和团队名称不能为空");
        }
    }

    private void validateProject(ProjectUpsertRequest request) {
        if (request == null || isBlank(request.getProjectCode()) || isBlank(request.getProjectName())
            || request.getTeamId() == null || isBlank(request.getProjectType()) || isBlank(request.getStatus())
            || isBlank(request.getPlannedStartDate()) || isBlank(request.getPlannedEndDate())) {
            throw new IllegalArgumentException("项目信息不完整");
        }
    }

    private void validateIteration(IterationUpsertRequest request) {
        if (request == null || request.getProjectId() == null || isBlank(request.getIterationCode())
            || isBlank(request.getIterationName()) || isBlank(request.getIterationType())
            || isBlank(request.getStatus()) || isBlank(request.getPlannedStartDate()) || isBlank(request.getPlannedEndDate())) {
            throw new IllegalArgumentException("周期信息不完整");
        }
    }

    private void validateRequirement(RequirementUpsertRequest request) {
        if (request == null || request.getProjectId() == null || request.getIterationId() == null
            || isBlank(request.getRequirementType()) || isBlank(request.getTitle())
            || isBlank(request.getCurrentPhase()) || isBlank(request.getStatus())
            || request.getPriority() == null || isBlank(request.getPlannedStartTime()) || isBlank(request.getPlannedEndTime())) {
            throw new IllegalArgumentException("需求信息不完整");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String blankToNull(String value) {
        return isBlank(value) ? null : value.trim();
    }
}
