package com.projectman.backend.comment.service;

import com.projectman.backend.comment.dto.CommentCreateRequest;
import com.projectman.backend.comment.entity.CommentLog;
import com.projectman.backend.comment.mapper.CommentLogMapper;
import com.projectman.backend.management.vo.MutationResultVO;
import com.projectman.backend.session.service.PermissionService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CommentService {

    private final CommentLogMapper commentLogMapper;
    private final JdbcTemplate jdbcTemplate;
    private final PermissionService permissionService;

    public CommentService(CommentLogMapper commentLogMapper,
                          JdbcTemplate jdbcTemplate,
                          PermissionService permissionService) {
        this.commentLogMapper = commentLogMapper;
        this.jdbcTemplate = jdbcTemplate;
        this.permissionService = permissionService;
    }

    public MutationResultVO createComment(Long actorId, CommentCreateRequest request) {
        validate(request);
        long effectiveActorId = permissionService.resolveActorId(actorId);
        permissionService.getCurrentUser(effectiveActorId);

        CommentTarget target = resolveTarget(request);
        CommentLog log = new CommentLog()
            .setEntityType(target.entityType())
            .setEntityId(target.entityId())
            .setRequirementId(target.requirementId())
            .setTaskId(target.taskId())
            .setActionType("COMMENT")
            .setCommentType("COMMENT")
            .setOperatorUserId(effectiveActorId)
            .setContent(request.getContent().trim())
            .setCreatedAt(LocalDateTime.now());
        commentLogMapper.insert(log);

        return new MutationResultVO()
            .setId(log.getId())
            .setEntityType("COMMENT")
            .setMessage("评论已创建");
    }

    private CommentTarget resolveTarget(CommentCreateRequest request) {
        String entityType = request.getEntityType().trim().toUpperCase();
        if ("REQUIREMENT".equals(entityType)) {
            Long requirementId = request.getRequirementId() != null ? request.getRequirementId() : request.getEntityId();
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM requirement WHERE id = ? AND deleted = 0",
                Integer.class,
                requirementId
            );
            if (count == null || count == 0) {
                throw new IllegalArgumentException("需求不存在");
            }
            return new CommentTarget("REQUIREMENT", requirementId, requirementId, null);
        }

        if ("TASK".equals(entityType)) {
            Long taskId = request.getTaskId() != null ? request.getTaskId() : request.getEntityId();
            TaskContext taskContext = jdbcTemplate.queryForObject("""
                SELECT id, requirement_id
                FROM task
                WHERE id = ?
                  AND deleted = 0
                """, (rs, rowNum) -> new TaskContext(rs.getLong("id"), rs.getLong("requirement_id")), taskId);
            if (taskContext == null) {
                throw new IllegalArgumentException("任务不存在");
            }
            return new CommentTarget("TASK", taskContext.taskId(), taskContext.requirementId(), taskContext.taskId());
        }

        throw new IllegalArgumentException("不支持的评论实体类型");
    }

    private void validate(CommentCreateRequest request) {
        if (request == null || isBlank(request.getEntityType()) || isBlank(request.getContent())) {
            throw new IllegalArgumentException("评论信息不完整");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private record CommentTarget(String entityType, Long entityId, Long requirementId, Long taskId) {
    }

    private record TaskContext(Long taskId, Long requirementId) {
    }
}
