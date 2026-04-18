package com.projectman.backend.importer.controller;

import com.projectman.backend.importer.enums.ImportSourceType;
import com.projectman.backend.importer.service.ImportService;
import com.projectman.backend.importer.vo.ImportAdapterVO;
import com.projectman.backend.importer.vo.ImportBatchVO;
import com.projectman.backend.importer.vo.ImportExecutionVO;
import com.projectman.backend.importer.vo.ImportPreviewVO;
import com.projectman.backend.importer.vo.ImportTemplatePayload;
import com.projectman.backend.session.service.PermissionService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/imports")
public class ImportController {

    private final ImportService importService;
    private final PermissionService permissionService;

    public ImportController(ImportService importService,
                            PermissionService permissionService) {
        this.importService = importService;
        this.permissionService = permissionService;
    }

    @GetMapping("/adapters")
    public List<ImportAdapterVO> listAdapters(@RequestHeader(value = "X-User-Id", required = false) Long actorId) {
        permissionService.assertPermission(actorId, "VIEW_IMPORTS");
        return importService.listAdapters();
    }

    @GetMapping("/batches")
    public List<ImportBatchVO> listBatches(@RequestHeader(value = "X-User-Id", required = false) Long actorId) {
        permissionService.assertPermission(actorId, "VIEW_IMPORT_BATCHES");
        return importService.listBatches();
    }

    @GetMapping("/template")
    public ResponseEntity<ByteArrayResource> downloadTemplate(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                                              @RequestParam ImportSourceType sourceType) throws Exception {
        permissionService.assertPermission(actorId, "VIEW_IMPORTS");
        ImportTemplatePayload payload = importService.loadTemplate(sourceType);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + payload.getFileName() + "\"")
            .contentType(MediaType.parseMediaType(payload.getContentType()))
            .body(new ByteArrayResource(payload.getContent()));
    }

    @PostMapping("/preview")
    public ImportPreviewVO preview(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                   @RequestParam ImportSourceType sourceType,
                                   @RequestParam("file") MultipartFile file) throws Exception {
        permissionService.assertPermission(actorId, "EXECUTE_IMPORTS");
        return importService.preview(sourceType, file);
    }

    @PostMapping("/execute")
    public ImportExecutionVO execute(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                     @RequestParam ImportSourceType sourceType,
                                     @RequestParam("file") MultipartFile file,
                                     @RequestParam(defaultValue = "11") Long operatorUserId) throws Exception {
        permissionService.assertPermission(actorId, "EXECUTE_IMPORTS");
        return importService.execute(sourceType, file, operatorUserId);
    }
}
