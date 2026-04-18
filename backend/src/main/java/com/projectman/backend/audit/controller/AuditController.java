package com.projectman.backend.audit.controller;

import com.projectman.backend.audit.service.AuditExportService;
import com.projectman.backend.audit.service.AuditQueryService;
import com.projectman.backend.audit.vo.AuditLogVO;
import com.projectman.backend.session.service.PermissionService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditQueryService auditQueryService;
    private final AuditExportService auditExportService;
    private final PermissionService permissionService;

    public AuditController(AuditQueryService auditQueryService,
                           AuditExportService auditExportService,
                           PermissionService permissionService) {
        this.auditQueryService = auditQueryService;
        this.auditExportService = auditExportService;
        this.permissionService = permissionService;
    }

    @GetMapping("/logs")
    public List<AuditLogVO> listLogs(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                     @RequestParam(required = false) String entityType,
                                     @RequestParam(required = false) Long operatorUserId,
                                     @RequestParam(required = false) String actionType,
                                     @RequestParam(required = false) String dateFrom,
                                     @RequestParam(required = false) String dateTo,
                                     @RequestParam(required = false) String keyword,
                                     @RequestParam(required = false) Integer limit) {
        permissionService.assertPermission(actorId, "VIEW_AUDIT");
        return auditQueryService.listLogs(entityType, operatorUserId, actionType, dateFrom, dateTo, keyword, limit);
    }

    @GetMapping("/export")
    public ResponseEntity<ByteArrayResource> exportLogs(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                                        @RequestParam(required = false) String entityType,
                                                        @RequestParam(required = false) Long operatorUserId,
                                                        @RequestParam(required = false) String actionType,
                                                        @RequestParam(required = false) String dateFrom,
                                                        @RequestParam(required = false) String dateTo,
                                                        @RequestParam(required = false) String keyword,
                                                        @RequestParam(defaultValue = "csv") String format) {
        permissionService.assertPermission(actorId, "VIEW_AUDIT");
        byte[] payload = auditExportService.export(entityType, operatorUserId, actionType, dateFrom, dateTo, keyword, format);
        String normalizedFormat = "xlsx".equalsIgnoreCase(format) ? "xlsx" : "csv";
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"audit-logs." + normalizedFormat + "\"")
            .contentType(MediaType.parseMediaType("xlsx".equals(normalizedFormat)
                ? "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                : "text/csv"))
            .body(new ByteArrayResource(payload));
    }
}
