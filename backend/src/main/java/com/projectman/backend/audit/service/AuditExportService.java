package com.projectman.backend.audit.service;

import com.projectman.backend.audit.vo.AuditLogVO;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class AuditExportService {

    private final AuditQueryService auditQueryService;

    public AuditExportService(AuditQueryService auditQueryService) {
        this.auditQueryService = auditQueryService;
    }

    public byte[] exportCsv(String entityType, Long operatorUserId, String keyword) {
        List<AuditLogVO> rows = auditQueryService.listLogs(entityType, operatorUserId, keyword, 500);
        StringBuilder csv = new StringBuilder();
        csv.append("id,entityType,entityId,requirementId,taskId,actionType,commentType,operator,relatedTitle,content,createdAt\n");
        for (AuditLogVO row : rows) {
            csv.append(row.getId()).append(',')
                .append(escape(row.getEntityType())).append(',')
                .append(row.getEntityId()).append(',')
                .append(row.getRequirementId() == null ? "" : row.getRequirementId()).append(',')
                .append(row.getTaskId() == null ? "" : row.getTaskId()).append(',')
                .append(escape(row.getActionType())).append(',')
                .append(escape(row.getCommentType())).append(',')
                .append(escape(row.getOperator())).append(',')
                .append(escape(row.getRelatedTitle())).append(',')
                .append(escape(row.getContent())).append(',')
                .append(escape(row.getCreatedAt()))
                .append('\n');
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
