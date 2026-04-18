package com.projectman.backend.management.service;

import com.projectman.backend.management.vo.IterationSummaryVO;
import com.projectman.backend.management.vo.ProjectOverviewVO;
import com.projectman.backend.management.vo.RequirementSummaryVO;
import com.projectman.backend.management.vo.TeamMemberVO;
import com.projectman.backend.management.vo.TeamOverviewVO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ManagementQueryService {

    private final JdbcTemplate jdbcTemplate;

    public ManagementQueryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<TeamOverviewVO> listTeams() {
        List<TeamOverviewVO> teams = jdbcTemplate.query("""
            SELECT t.id,
                   t.team_code,
                   t.team_name,
                   t.description,
                   COUNT(DISTINCT ut.user_id) AS member_count,
                   COUNT(DISTINCT p.id) AS project_count
            FROM team t
            LEFT JOIN user_team ut ON ut.team_id = t.id
            LEFT JOIN user u ON u.id = ut.user_id AND u.deleted = 0 AND u.enabled = 1
            LEFT JOIN project p ON p.team_id = t.id AND p.deleted = 0
            WHERE t.deleted = 0
            GROUP BY t.id, t.team_code, t.team_name, t.description
            ORDER BY t.id
            """, (rs, rowNum) -> new TeamOverviewVO()
            .setTeamId(rs.getLong("id"))
            .setTeamCode(rs.getString("team_code"))
            .setTeamName(rs.getString("team_name"))
            .setDescription(rs.getString("description"))
            .setMemberCount(rs.getInt("member_count"))
            .setActiveProjectCount(rs.getInt("project_count")));

        for (TeamOverviewVO team : teams) {
            List<TeamMemberVO> members = jdbcTemplate.query("""
                SELECT u.id,
                       u.display_name,
                       u.email,
                       COALESCE(group_concat(DISTINCT r.role_name), '成员') AS role_names
                FROM user_team ut
                JOIN user u ON u.id = ut.user_id
                LEFT JOIN user_role ur ON ur.user_id = u.id AND (ur.team_id = ut.team_id OR ur.team_id IS NULL)
                LEFT JOIN role r ON r.id = ur.role_id
                WHERE ut.team_id = ?
                  AND u.deleted = 0
                  AND u.enabled = 1
                GROUP BY u.id, u.display_name, u.email
                ORDER BY u.id
                """, (rs, rowNum) -> new TeamMemberVO()
                .setUserId(rs.getLong("id"))
                .setDisplayName(rs.getString("display_name"))
                .setEmail(rs.getString("email"))
                .setRoles(rs.getString("role_names").replace(",", " / ")), team.getTeamId());
            team.setMembers(members);
        }

        return teams;
    }

    public List<ProjectOverviewVO> listProjects() {
        List<ProjectOverviewVO> projects = jdbcTemplate.query("""
            SELECT p.id,
                   p.project_code,
                   p.project_name,
                   p.project_type,
                   p.status,
                   COALESCE(t.team_name, '未分组') AS team_name,
                   COALESCE(u.display_name, '未分配') AS owner_name,
                   COUNT(DISTINCT r.id) AS requirement_count
            FROM project p
            LEFT JOIN team t ON t.id = p.team_id
            LEFT JOIN user u ON u.id = p.owner_user_id
            LEFT JOIN requirement r ON r.project_id = p.id AND r.deleted = 0
            WHERE p.deleted = 0
            GROUP BY p.id, p.project_code, p.project_name, p.project_type, p.status, team_name, owner_name
            ORDER BY p.id
            """, (rs, rowNum) -> new ProjectOverviewVO()
            .setProjectId(rs.getLong("id"))
            .setProjectCode(rs.getString("project_code"))
            .setProjectName(rs.getString("project_name"))
            .setProjectType(rs.getString("project_type"))
            .setStatus(rs.getString("status"))
            .setTeamName(rs.getString("team_name"))
            .setOwner(rs.getString("owner_name"))
            .setRequirementCount(rs.getInt("requirement_count")));

        for (ProjectOverviewVO project : projects) {
            List<IterationSummaryVO> iterations = jdbcTemplate.query("""
                SELECT id,
                       iteration_code,
                       iteration_name,
                       iteration_type,
                       status,
                       planned_start_date,
                       planned_end_date
                FROM iteration
                WHERE project_id = ?
                  AND deleted = 0
                ORDER BY planned_end_date DESC
                """, (rs, rowNum) -> new IterationSummaryVO()
                .setIterationId(rs.getLong("id"))
                .setIterationCode(rs.getString("iteration_code"))
                .setIterationName(rs.getString("iteration_name"))
                .setIterationType(rs.getString("iteration_type"))
                .setStatus(rs.getString("status"))
                .setPlannedStartDate(rs.getString("planned_start_date"))
                .setPlannedEndDate(rs.getString("planned_end_date")), project.getProjectId());
            project.setIterations(iterations);
        }

        return projects;
    }

    public List<RequirementSummaryVO> listRequirements(String requirementType, String keyword) {
        StringBuilder sql = new StringBuilder("""
            SELECT r.id,
                   r.requirement_no,
                   r.title,
                   r.requirement_type,
                   r.current_phase,
                   r.status,
                   p.project_name,
                   i.iteration_name,
                   COALESCE(u.display_name, '未分配') AS owner_name,
                   r.estimated_hours,
                   r.actual_hours,
                   r.planned_end_time,
                   (
                     SELECT COUNT(1)
                     FROM task t
                     WHERE t.requirement_id = r.id
                       AND t.deleted = 0
                       AND (t.overdue_flag = 1 OR (t.delay_reason IS NOT NULL AND t.delay_reason != ''))
                   ) AS delayed_task_count
            FROM requirement r
            JOIN project p ON p.id = r.project_id
            JOIN iteration i ON i.id = r.iteration_id
            LEFT JOIN user u ON u.id = r.owner_user_id
            WHERE r.deleted = 0
            """);
        List<Object> args = new ArrayList<>();
        if (requirementType != null && !requirementType.isBlank()) {
            sql.append(" AND r.requirement_type = ? ");
            args.add(requirementType.trim().toUpperCase());
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (r.title LIKE ? OR r.requirement_no LIKE ?) ");
            String pattern = "%" + keyword.trim() + "%";
            args.add(pattern);
            args.add(pattern);
        }
        sql.append(" ORDER BY r.updated_at DESC, r.id DESC ");

        return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> new RequirementSummaryVO()
            .setRequirementId(rs.getLong("id"))
            .setRequirementNo(rs.getString("requirement_no"))
            .setTitle(rs.getString("title"))
            .setRequirementType(rs.getString("requirement_type"))
            .setCurrentPhase(rs.getString("current_phase"))
            .setStatus(rs.getString("status"))
            .setProjectName(rs.getString("project_name"))
            .setIterationName(rs.getString("iteration_name"))
            .setOwner(rs.getString("owner_name"))
            .setEstimatedHours(rs.getDouble("estimated_hours"))
            .setActualHours(rs.getDouble("actual_hours"))
            .setDelayedTaskCount(rs.getInt("delayed_task_count"))
            .setPlannedEndTime(rs.getString("planned_end_time")), args.toArray());
    }
}
