package com.projectman.backend.importer.service;

import com.projectman.backend.importer.enums.ImportSourceType;
import com.projectman.backend.importer.model.ImportRowDraft;
import com.projectman.backend.importer.vo.ImportAdapterVO;
import com.projectman.backend.importer.vo.ImportBatchVO;
import com.projectman.backend.importer.vo.ImportExecutionVO;
import com.projectman.backend.importer.vo.ImportPreviewRowVO;
import com.projectman.backend.importer.vo.ImportPreviewVO;
import com.projectman.backend.importer.vo.ImportTemplatePayload;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ImportService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Map<ImportSourceType, ExternalImportAdapter> adapters;
    private final JdbcTemplate jdbcTemplate;

    public ImportService(List<ExternalImportAdapter> adapters, JdbcTemplate jdbcTemplate) {
        this.adapters = adapters.stream().collect(Collectors.toMap(ExternalImportAdapter::sourceType, adapter -> adapter, (left, right) -> left, LinkedHashMap::new));
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ImportAdapterVO> listAdapters() {
        return adapters.values().stream()
            .map(adapter -> new ImportAdapterVO()
                .setSourceType(adapter.sourceType().name())
                .setDisplayName(adapter.displayName())
                .setExecutable(adapter.executable())
                .setAcceptedFileTypes(new ArrayList<>(adapter.acceptedFileTypes()))
                .setDescription(switch (adapter.sourceType()) {
                    case EXCEL -> "适合按模板批量导入 Requirement 和 Task。";
                    case GIT -> "适合导入 Git 导出的结构化 JSON。";
                    case ZENTAO -> "当前仅预留禅道适配接口。";
                }))
            .toList();
    }

    public List<ImportBatchVO> listBatches() {
        return jdbcTemplate.query("""
            SELECT id, source_system, batch_no, file_name, status, total_count, success_count, failure_count,
                   error_message, created_at, updated_at
            FROM import_batch
            ORDER BY created_at DESC, id DESC
            LIMIT 20
            """, (rs, rowNum) -> new ImportBatchVO()
            .setId(rs.getLong("id"))
            .setSourceSystem(rs.getString("source_system"))
            .setBatchNo(rs.getString("batch_no"))
            .setFileName(rs.getString("file_name"))
            .setStatus(rs.getString("status"))
            .setTotalCount(rs.getInt("total_count"))
            .setSuccessCount(rs.getInt("success_count"))
            .setFailureCount(rs.getInt("failure_count"))
            .setErrorMessage(rs.getString("error_message"))
            .setCreatedAt(rs.getString("created_at"))
            .setUpdatedAt(rs.getString("updated_at")));
    }

    public ImportTemplatePayload loadTemplate(ImportSourceType sourceType) throws Exception {
        return switch (sourceType) {
            case EXCEL -> buildExcelTemplate();
            case GIT -> new ImportTemplatePayload()
                .setFileName("git-import-template.json")
                .setContentType("application/json")
                .setContent("""
                    [
                      {
                        "projectName": "Phoenix",
                        "iterationName": "Phoenix 2.4.0",
                        "requirementTitle": "Git 导入的需求",
                        "requirementType": "PRODUCT",
                        "taskTitle": "Git 导入任务",
                        "taskType": "DEV_TASK",
                        "assignee": "Ming",
                        "collaboratorRole": "开发",
                        "estimatedHours": 6,
                        "plannedStartTime": "2026-04-21 09:00:00",
                        "plannedEndTime": "2026-04-21 18:00:00",
                        "priority": 2,
                        "description": "来自 Git 导出的结构化任务",
                        "sourceSystem": "GIT",
                        "externalId": "git-task-template-001"
                      }
                    ]
                    """.getBytes(StandardCharsets.UTF_8));
            case ZENTAO -> new ImportTemplatePayload()
                .setFileName("zentao-adapter-template.json")
                .setContentType("application/json")
                .setContent("""
                    {
                      "version": "please-fill-zentao-version",
                      "notes": "禅道不同版本表结构不稳定，请按版本单独实现适配器。",
                      "suggested_fields": [
                        "projectName",
                        "iterationName",
                        "requirementTitle",
                        "taskTitle",
                        "taskType",
                        "assignee",
                        "estimatedHours",
                        "plannedStartTime",
                        "plannedEndTime",
                        "externalId"
                      ]
                    }
                    """.getBytes(StandardCharsets.UTF_8));
        };
    }

    public ImportPreviewVO preview(ImportSourceType sourceType, MultipartFile file) throws Exception {
        ExternalImportAdapter adapter = requireAdapter(sourceType);
        List<ImportRowDraft> drafts = adapter.parse(file);
        return buildPreview(sourceType, drafts, adapter.executable()
            ? "预览已生成，可继续执行导入。"
            : "当前适配器仅支持预留，不支持执行导入。");
    }

    @Transactional(rollbackFor = Exception.class)
    public ImportExecutionVO execute(ImportSourceType sourceType, MultipartFile file, Long operatorUserId) throws Exception {
        ExternalImportAdapter adapter = requireAdapter(sourceType);
        if (!adapter.executable()) {
            throw new IllegalStateException("当前导入源仅支持接口预留，不支持执行导入。");
        }

        List<ImportRowDraft> drafts = adapter.parse(file);
        List<ImportRowDraft> invalidDrafts = drafts.stream().filter(draft -> !draft.isValid()).toList();
        String batchNo = "IMP-" + sourceType.name() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        createBatch(batchNo, sourceType, file.getOriginalFilename(), drafts.size(), operatorUserId);

        if (!invalidDrafts.isEmpty()) {
            jdbcTemplate.update("""
                UPDATE import_batch
                SET status = 'FAILED',
                    failure_count = ?,
                    error_message = ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE batch_no = ?
                """, invalidDrafts.size(), "存在无效数据行，已阻止落库。", batchNo);
            return new ImportExecutionVO()
                .setBatchNo(batchNo)
                .setSourceType(sourceType.name())
                .setStatus("FAILED")
                .setTotalCount(drafts.size())
                .setSuccessCount(0)
                .setFailureCount(invalidDrafts.size())
                .setMessage("存在无效数据行，未执行导入。");
        }

        Map<String, Long> requirementIds = new LinkedHashMap<>();
        int successCount = 0;
        for (ImportRowDraft draft : drafts) {
            Long projectId = findProjectId(draft.getProjectName());
            Long iterationId = findIterationId(projectId, draft.getIterationName());
            Long assigneeId = findUserId(draft.getAssignee());

            String requirementKey = projectId + "|" + iterationId + "|" + draft.getRequirementTitle() + "|" + draft.getRequirementType();
            Long requirementId = requirementIds.computeIfAbsent(requirementKey,
                key -> insertRequirement(projectId, iterationId, draft, assigneeId));

            insertTask(requirementId, projectId, iterationId, draft, assigneeId);
            successCount++;
        }

        refreshRequirementEstimates(requirementIds.values());
        jdbcTemplate.update("""
            UPDATE import_batch
            SET status = 'SUCCESS',
                success_count = ?,
                failure_count = 0,
                updated_at = CURRENT_TIMESTAMP
            WHERE batch_no = ?
            """, successCount, batchNo);

        return new ImportExecutionVO()
            .setBatchNo(batchNo)
            .setSourceType(sourceType.name())
            .setStatus("SUCCESS")
            .setTotalCount(drafts.size())
            .setSuccessCount(successCount)
            .setFailureCount(0)
            .setMessage("已完成导入，并落库 Requirement / Task。");
    }

    private ImportPreviewVO buildPreview(ImportSourceType sourceType, List<ImportRowDraft> drafts, String message) {
        List<ImportPreviewRowVO> rows = drafts.stream()
            .map(draft -> new ImportPreviewRowVO()
                .setRowNumber(draft.getRowNumber())
                .setRequirementTitle(draft.getRequirementTitle())
                .setTaskTitle(draft.getTaskTitle())
                .setAssignee(draft.getAssignee())
                .setTaskType(draft.getTaskType())
                .setValid(draft.isValid())
                .setErrors(draft.getErrors()))
            .toList();

        long validRows = drafts.stream().filter(ImportRowDraft::isValid).count();
        return new ImportPreviewVO()
            .setSourceType(sourceType.name())
            .setTotalRows(drafts.size())
            .setValidRows((int) validRows)
            .setInvalidRows(drafts.size() - (int) validRows)
            .setMessage(message)
            .setRows(rows);
    }

    private ExternalImportAdapter requireAdapter(ImportSourceType sourceType) {
        ExternalImportAdapter adapter = adapters.get(sourceType);
        if (adapter == null) {
            throw new IllegalArgumentException("未找到导入适配器: " + sourceType);
        }
        return adapter;
    }

    private ImportTemplatePayload buildExcelTemplate() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("导入模板");
            var header = sheet.createRow(0);
            String[] headers = {
                "项目名称", "迭代名称或研究周期名称", "Requirement 标题", "Requirement 类型", "Task 标题", "Task 类型",
                "责任人", "协作角色", "预估工时", "计划开始时间", "计划结束时间", "优先级", "描述", "来源系统标识", "来源单号或外部 ID"
            };
            for (int i = 0; i < headers.length; i++) {
                header.createCell(i).setCellValue(headers[i]);
            }
            var row = sheet.createRow(1);
            row.createCell(0).setCellValue("Phoenix");
            row.createCell(1).setCellValue("Phoenix 2.4.0");
            row.createCell(2).setCellValue("Excel 导入的需求");
            row.createCell(3).setCellValue("PRODUCT");
            row.createCell(4).setCellValue("Excel 导入任务");
            row.createCell(5).setCellValue("DEV_TASK");
            row.createCell(6).setCellValue("Ming");
            row.createCell(7).setCellValue("开发");
            row.createCell(8).setCellValue("8");
            row.createCell(9).setCellValue("2026-04-21 09:00:00");
            row.createCell(10).setCellValue("2026-04-22 18:00:00");
            row.createCell(11).setCellValue("2");
            row.createCell(12).setCellValue("Excel 批量导入示例");
            row.createCell(13).setCellValue("EXCEL");
            row.createCell(14).setCellValue("excel-task-template-001");
            workbook.write(outputStream);
            return new ImportTemplatePayload()
                .setFileName("excel-import-template.xlsx")
                .setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .setContent(outputStream.toByteArray());
        }
    }

    private void createBatch(String batchNo, ImportSourceType sourceType, String fileName, int totalCount, Long operatorUserId) {
        jdbcTemplate.update("""
            INSERT INTO import_batch (
                source_system, batch_no, file_name, status, total_count, success_count, failure_count,
                operator_user_id, error_message, created_at, updated_at
            ) VALUES (?, ?, ?, 'PENDING', ?, 0, 0, ?, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            """, sourceType.name(), batchNo, fileName, totalCount, operatorUserId);
    }

    private Long findProjectId(String projectName) {
        Long projectId = jdbcTemplate.queryForObject("""
            SELECT id
            FROM project
            WHERE project_name = ?
              AND deleted = 0
            LIMIT 1
            """, Long.class, projectName);
        if (projectId == null) {
            throw new IllegalArgumentException("项目不存在: " + projectName);
        }
        return projectId;
    }

    private Long findIterationId(Long projectId, String iterationName) {
        Long iterationId = jdbcTemplate.queryForObject("""
            SELECT id
            FROM iteration
            WHERE project_id = ?
              AND iteration_name = ?
              AND deleted = 0
            LIMIT 1
            """, Long.class, projectId, iterationName);
        if (iterationId == null) {
            throw new IllegalArgumentException("迭代/研究周期不存在: " + iterationName);
        }
        return iterationId;
    }

    private Long findUserId(String assignee) {
        Long userId = jdbcTemplate.queryForObject("""
            SELECT id
            FROM user
            WHERE (display_name = ? OR username = ?)
              AND deleted = 0
              AND enabled = 1
            LIMIT 1
            """, Long.class, assignee, assignee);
        if (userId == null) {
            throw new IllegalArgumentException("责任人不存在: " + assignee);
        }
        return userId;
    }

    private Long insertRequirement(Long projectId, Long iterationId, ImportRowDraft draft, Long ownerUserId) {
        String requirementNo = "IMP-REQ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String workflowType = "RESEARCH".equalsIgnoreCase(draft.getRequirementType()) ? "RESEARCH" : "ITERATION";
        jdbcTemplate.update("""
            INSERT INTO requirement (
                requirement_no, project_id, iteration_id, requirement_type, workflow_type, title, description,
                proposer_user_id, owner_user_id, current_phase, status, priority, estimated_hours, actual_hours,
                planned_start_time, planned_end_time, actual_start_time, actual_end_time, acceptance_result,
                deleted, created_at, updated_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'CREATED', 'CREATED', ?, 0, 0, ?, ?, NULL, NULL, NULL, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            """,
            requirementNo,
            projectId,
            iterationId,
            draft.getRequirementType(),
            workflowType,
            draft.getRequirementTitle(),
            draft.getDescription(),
            ownerUserId,
            ownerUserId,
            draft.getPriority(),
            formatDateTime(draft.getPlannedStartTime()),
            formatDateTime(draft.getPlannedEndTime()));
        return jdbcTemplate.queryForObject("SELECT id FROM requirement WHERE requirement_no = ?", Long.class, requirementNo);
    }

    private void insertTask(Long requirementId, Long projectId, Long iterationId, ImportRowDraft draft, Long assigneeId) {
        String normalizedSourceSystem = draft.getSourceSystem() == null ? "IMPORT" : draft.getSourceSystem().toUpperCase();
        if (draft.getExternalId() != null && !draft.getExternalId().isBlank()) {
            Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(1)
                FROM task
                WHERE source_system = ?
                  AND external_id = ?
                """, Integer.class, normalizedSourceSystem, draft.getExternalId());
            if (count != null && count > 0) {
                return;
            }
        }

        jdbcTemplate.update("""
            INSERT INTO task (
                requirement_id, parent_task_id, project_id, iteration_id, title, description, task_type, phase, status,
                priority, assignee_user_id, reporter_user_id, reviewer_user_id, estimated_hours, actual_hours,
                planned_start_time, planned_end_time, actual_start_time, actual_end_time, overdue_flag, delay_reason,
                source_system, external_id, deleted, created_at, updated_at
            ) VALUES (?, NULL, ?, ?, ?, ?, ?, ?, 'TODO', ?, ?, NULL, NULL, ?, NULL, ?, ?, NULL, NULL, 0, NULL, ?, ?, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            """,
            requirementId,
            projectId,
            iterationId,
            draft.getTaskTitle(),
            draft.getDescription(),
            draft.getTaskType(),
            resolvePhase(draft.getTaskType()),
            draft.getPriority(),
            assigneeId,
            draft.getEstimatedHours(),
            formatDateTime(draft.getPlannedStartTime()),
            formatDateTime(draft.getPlannedEndTime()),
            normalizedSourceSystem,
            draft.getExternalId());
    }

    private void refreshRequirementEstimates(Iterable<Long> requirementIds) {
        for (Long requirementId : requirementIds) {
            BigDecimal total = jdbcTemplate.queryForObject("""
                SELECT COALESCE(SUM(estimated_hours), 0)
                FROM task
                WHERE requirement_id = ?
                  AND deleted = 0
                """, BigDecimal.class, requirementId);
            jdbcTemplate.update("""
                UPDATE requirement
                SET estimated_hours = ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """, total, requirementId);
        }
    }

    private String resolvePhase(String taskType) {
        return switch (taskType) {
            case "ARCH_DESIGN" -> "架构设计";
            case "ARCH_REVIEW" -> "架构评审";
            case "PRODUCT_DESIGN" -> "产品设计";
            case "PRODUCT_REVIEW" -> "产品评审";
            case "UI_DESIGN" -> "UI 设计";
            case "UI_REVIEW" -> "UI 评审";
            case "DEV_TASK", "DEV_ANALYSIS" -> "开发执行";
            case "TEST_DESIGN" -> "测试点评估";
            case "TEST_EXECUTE" -> "测试执行";
            case "BUG_FIX" -> "缺陷修复";
            case "RESEARCH_TASK" -> "实验验证";
            default -> "任务导入";
        };
    }

    private String formatDateTime(LocalDateTime value) {
        return value.format(DATE_TIME_FORMATTER);
    }
}
