package com.projectman.backend.audit.service;

import com.projectman.backend.common.util.ExcelExportSupport;
import com.projectman.backend.audit.vo.AuditLogVO;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

@Service
public class AuditExportService {

    private final AuditQueryService auditQueryService;

    public AuditExportService(AuditQueryService auditQueryService) {
        this.auditQueryService = auditQueryService;
    }

    public byte[] exportCsv(String entityType, Long operatorUserId, String keyword) {
        return exportCsv(entityType, operatorUserId, null, null, null, keyword);
    }

    public byte[] exportCsv(String entityType,
                            Long operatorUserId,
                            String actionType,
                            String dateFrom,
                            String dateTo,
                            String keyword) {
        List<AuditLogVO> rows = auditQueryService.listLogs(entityType, operatorUserId, actionType, dateFrom, dateTo, keyword, 500);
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

    public byte[] export(String entityType,
                         Long operatorUserId,
                         String actionType,
                         String dateFrom,
                         String dateTo,
                         String keyword,
                         String format) {
        if (!"xlsx".equalsIgnoreCase(format)) {
            return exportCsv(entityType, operatorUserId, actionType, dateFrom, dateTo, keyword);
        }
        List<AuditLogVO> rows = auditQueryService.listLogs(entityType, operatorUserId, actionType, dateFrom, dateTo, keyword, 500);
        List<? extends List<?>> workbookRows = rows.stream()
            .map(row -> Arrays.asList(
                row.getId(),
                safe(row.getEntityType()),
                safe(row.getEntityId()),
                safe(row.getRequirementId()),
                safe(row.getTaskId()),
                safe(row.getActionType()),
                safe(row.getCommentType()),
                safe(row.getOperator()),
                safe(row.getRelatedTitle()),
                safe(row.getContent()),
                safe(row.getCreatedAt())
            ))
            .toList();
        return ExcelExportSupport.buildWorkbook("audit-logs", List.of(
            "id", "entityType", "entityId", "requirementId", "taskId", "actionType",
            "commentType", "operator", "relatedTitle", "content", "createdAt"
        ), workbookRows);
    }

    private Object safe(Object value) {
        return value == null ? "" : value;
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
