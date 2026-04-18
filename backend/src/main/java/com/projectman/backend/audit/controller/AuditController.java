package com.projectman.backend.audit.controller;

import com.projectman.backend.audit.service.AuditExportService;
import com.projectman.backend.audit.service.AuditQueryService;
import com.projectman.backend.audit.vo.AuditLogVO;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditQueryService auditQueryService;
    private final AuditExportService auditExportService;

    public AuditController(AuditQueryService auditQueryService, AuditExportService auditExportService) {
        this.auditQueryService = auditQueryService;
        this.auditExportService = auditExportService;
    }

    @GetMapping("/logs")
    public List<AuditLogVO> listLogs(@RequestParam(required = false) String entityType,
                                     @RequestParam(required = false) Long operatorUserId,
                                     @RequestParam(required = false) String keyword,
                                     @RequestParam(required = false) Integer limit) {
        return auditQueryService.listLogs(entityType, operatorUserId, keyword, limit);
    }

    @GetMapping("/export")
    public ResponseEntity<ByteArrayResource> exportLogs(@RequestParam(required = false) String entityType,
                                                        @RequestParam(required = false) Long operatorUserId,
                                                        @RequestParam(required = false) String keyword) {
        byte[] payload = auditExportService.exportCsv(entityType, operatorUserId, keyword);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"audit-logs.csv\"")
            .contentType(MediaType.parseMediaType("text/csv"))
            .body(new ByteArrayResource(payload));
    }
}
