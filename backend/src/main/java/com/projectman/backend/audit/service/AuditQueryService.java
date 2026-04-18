package com.projectman.backend.audit.service;

import com.projectman.backend.audit.vo.AuditLogVO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AuditQueryService {

    private final JdbcTemplate jdbcTemplate;

    public AuditQueryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<AuditLogVO> listLogs(String entityType, Long operatorUserId, String keyword, Integer limit) {
        return listLogs(entityType, operatorUserId, null, null, null, keyword, limit);
    }

    public List<AuditLogVO> listLogs(String entityType,
                                     Long operatorUserId,
                                     String actionType,
                                     String dateFrom,
                                     String dateTo,
                                     String keyword,
                                     Integer limit) {
        StringBuilder sql = new StringBuilder("""
            SELECT c.id,
                   c.entity_type,
                   c.entity_id,
                   c.requirement_id,
                   c.task_id,
                   c.action_type,
                   c.comment_type,
                   c.content,
                   c.created_at,
                   COALESCE(u.display_name, '系统') AS operator_name,
                   COALESCE(t.title, r.title, '未命名实体') AS related_title
            FROM comment_log c
            LEFT JOIN user u ON u.id = c.operator_user_id
            LEFT JOIN task t ON t.id = c.task_id
            LEFT JOIN requirement r ON r.id = c.requirement_id
            WHERE 1 = 1
            """);
        List<Object> args = new ArrayList<>();
        if (entityType != null && !entityType.isBlank()) {
            sql.append(" AND c.entity_type = ? ");
            args.add(entityType.trim().toUpperCase());
        }
        if (operatorUserId != null) {
            sql.append(" AND c.operator_user_id = ? ");
            args.add(operatorUserId);
        }
        if (actionType != null && !actionType.isBlank()) {
            sql.append(" AND c.action_type = ? ");
            args.add(actionType.trim().toUpperCase());
        }
        if (dateFrom != null && !dateFrom.isBlank()) {
            sql.append(" AND c.created_at >= ? ");
            args.add(dateFrom.trim());
        }
        if (dateTo != null && !dateTo.isBlank()) {
            sql.append(" AND c.created_at <= ? ");
            args.add(dateTo.trim());
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (c.content LIKE ? OR COALESCE(t.title, r.title, '') LIKE ?) ");
            String pattern = "%" + keyword.trim() + "%";
            args.add(pattern);
            args.add(pattern);
        }
        sql.append(" ORDER BY c.created_at DESC, c.id DESC ");
        sql.append(" LIMIT ").append(limit == null || limit <= 0 ? 100 : Math.min(limit, 500));

        return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> new AuditLogVO()
            .setId(rs.getLong("id"))
            .setEntityType(rs.getString("entity_type"))
            .setEntityId(getLong(rs.getObject("entity_id")))
            .setRequirementId(getLong(rs.getObject("requirement_id")))
            .setTaskId(getLong(rs.getObject("task_id")))
            .setActionType(rs.getString("action_type"))
            .setCommentType(rs.getString("comment_type"))
            .setOperator(rs.getString("operator_name"))
            .setRelatedTitle(rs.getString("related_title"))
            .setContent(rs.getString("content"))
            .setCreatedAt(rs.getString("created_at")), args.toArray());
    }

    private Long getLong(Object value) {
        return value == null ? null : ((Number) value).longValue();
    }
}
