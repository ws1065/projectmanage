package com.projectman.backend.session.service;

import com.projectman.backend.session.vo.SessionActorVO;
import com.projectman.backend.session.vo.SessionUserVO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class PermissionService {

    private static final long DEFAULT_ACTOR_ID = 11L;

    private final JdbcTemplate jdbcTemplate;

    public PermissionService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public SessionUserVO getCurrentUser(Long actorId) {
        long effectiveActorId = actorId == null ? DEFAULT_ACTOR_ID : actorId;
        SessionActorVO actor = jdbcTemplate.queryForObject("""
            SELECT u.id,
                   u.username,
                   u.display_name,
                   COALESCE(t.team_name, '未分组') AS team_name,
                   COALESCE(group_concat(DISTINCT r.role_name), '成员') AS role_names
            FROM user u
            LEFT JOIN team t ON t.id = u.primary_team_id
            LEFT JOIN user_role ur ON ur.user_id = u.id
            LEFT JOIN role r ON r.id = ur.role_id
            WHERE u.id = ?
              AND u.deleted = 0
              AND u.enabled = 1
            GROUP BY u.id, u.username, u.display_name, t.team_name
            """, (rs, rowNum) -> new SessionActorVO()
            .setUserId(rs.getLong("id"))
            .setUsername(rs.getString("username"))
            .setDisplayName(rs.getString("display_name"))
            .setTeamName(rs.getString("team_name"))
            .setRoles(rs.getString("role_names").replace(",", " / ")), effectiveActorId);

        List<String> permissions = buildPermissions(actor);
        return new SessionUserVO()
            .setUserId(actor.getUserId())
            .setUsername(actor.getUsername())
            .setDisplayName(actor.getDisplayName())
            .setTeamName(actor.getTeamName())
            .setRoles(actor.getRoles())
            .setPermissions(permissions);
    }

    public List<SessionActorVO> listActors() {
        return jdbcTemplate.query("""
            SELECT u.id,
                   u.username,
                   u.display_name,
                   COALESCE(t.team_name, '未分组') AS team_name,
                   COALESCE(group_concat(DISTINCT r.role_name), '成员') AS role_names
            FROM user u
            LEFT JOIN team t ON t.id = u.primary_team_id
            LEFT JOIN user_role ur ON ur.user_id = u.id
            LEFT JOIN role r ON r.id = ur.role_id
            WHERE u.deleted = 0
              AND u.enabled = 1
            GROUP BY u.id, u.username, u.display_name, t.team_name
            ORDER BY u.id
            """, (rs, rowNum) -> new SessionActorVO()
            .setUserId(rs.getLong("id"))
            .setUsername(rs.getString("username"))
            .setDisplayName(rs.getString("display_name"))
            .setTeamName(rs.getString("team_name"))
            .setRoles(rs.getString("role_names").replace(",", " / ")));
    }

    public void assertPermission(Long actorId, String permission) {
        SessionUserVO sessionUser = getCurrentUser(actorId);
        if (!sessionUser.getPermissions().contains(permission)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "当前用户无权限执行操作: " + permission);
        }
    }

    public long resolveActorId(Long actorId) {
        return actorId == null ? DEFAULT_ACTOR_ID : actorId;
    }

    private List<String> buildPermissions(SessionActorVO actor) {
        Set<String> permissions = new LinkedHashSet<>();
        permissions.add("VIEW_DASHBOARD");
        permissions.add("VIEW_REQUIREMENTS");
        permissions.add("VIEW_TASKS");

        String normalizedRoles = actor.getRoles() == null ? "" : actor.getRoles();
        boolean isProductManager = "helen".equalsIgnoreCase(actor.getUsername()) || normalizedRoles.contains("产品经理");
        boolean isResearchLead = normalizedRoles.contains("研究负责人");
        boolean isArchitect = normalizedRoles.contains("架构师");
        boolean isTester = normalizedRoles.contains("测试");

        if (isProductManager || isResearchLead) {
            permissions.add("VIEW_MANAGEMENT");
            permissions.add("VIEW_NOTIFICATIONS");
            permissions.add("VIEW_IMPORTS");
            permissions.add("VIEW_IMPORT_BATCHES");
        }

        if (isProductManager || isResearchLead || isArchitect || isTester) {
            permissions.add("EXPORT_REPORTS");
        }

        if (isProductManager) {
            permissions.add("VIEW_AUDIT");
            permissions.add("VIEW_NOTIFICATION_CHANNELS");
            permissions.add("VERIFY_NOTIFICATION_CHANNELS");
        }

        if (isProductManager) {
            permissions.add("MANAGE_TEAMS");
            permissions.add("MANAGE_PROJECTS");
            permissions.add("MANAGE_ITERATIONS");
            permissions.add("MANAGE_REQUIREMENTS");
            permissions.add("MANAGE_TASKS");
            permissions.add("MANAGE_NOTIFICATIONS");
            permissions.add("DISPATCH_NOTIFICATIONS");
            permissions.add("EXECUTE_IMPORTS");
        } else if (isResearchLead) {
            permissions.add("MANAGE_ITERATIONS");
            permissions.add("MANAGE_REQUIREMENTS");
            permissions.add("MANAGE_TASKS");
            permissions.add("EXECUTE_IMPORTS");
            permissions.add("VIEW_NOTIFICATION_CHANNELS");
            permissions.add("VERIFY_NOTIFICATION_CHANNELS");
        }

        return new ArrayList<>(permissions);
    }
}
