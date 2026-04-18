package com.projectman.backend.importer.service.adapter;

import com.projectman.backend.importer.enums.ImportSourceType;
import com.projectman.backend.importer.model.ImportRowDraft;
import com.projectman.backend.importer.service.ExternalImportAdapter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class ExcelImportAdapter implements ExternalImportAdapter {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public ImportSourceType sourceType() {
        return ImportSourceType.EXCEL;
    }

    @Override
    public String displayName() {
        return "Excel 批量导入";
    }

    @Override
    public boolean executable() {
        return true;
    }

    @Override
    public List<String> acceptedFileTypes() {
        return List.of(".xlsx");
    }

    @Override
    public List<ImportRowDraft> parse(MultipartFile file) throws Exception {
        List<ImportRowDraft> drafts = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();
        try (InputStream inputStream = file.getInputStream(); XSSFWorkbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                return drafts;
            }
            Map<String, Integer> headers = ImportParsingSupport.readHeaders(sheet.getRow(0), formatter);
            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null || ImportParsingSupport.isRowEmpty(row, formatter)) {
                    continue;
                }
                ImportRowDraft draft = new ImportRowDraft()
                    .setRowNumber(rowIndex + 1)
                    .setProjectName(readCell(row, headers, "项目名称", formatter))
                    .setIterationName(readCell(row, headers, "迭代名称或研究周期名称", formatter))
                    .setRequirementTitle(readCell(row, headers, "Requirement 标题", formatter))
                    .setRequirementType(readCell(row, headers, "Requirement 类型", formatter))
                    .setTaskTitle(readCell(row, headers, "Task 标题", formatter))
                    .setTaskType(readCell(row, headers, "Task 类型", formatter))
                    .setAssignee(readCell(row, headers, "责任人", formatter))
                    .setCollaboratorRole(readCell(row, headers, "协作角色", formatter))
                    .setEstimatedHours(parseDecimal(readCell(row, headers, "预估工时", formatter)))
                    .setPlannedStartTime(parseDateTime(readCell(row, headers, "计划开始时间", formatter)))
                    .setPlannedEndTime(parseDateTime(readCell(row, headers, "计划结束时间", formatter)))
                    .setPriority(parseInteger(readCell(row, headers, "优先级", formatter), 3))
                    .setDescription(readCell(row, headers, "描述", formatter))
                    .setSourceSystem(defaultIfBlank(readCell(row, headers, "来源系统标识", formatter), "EXCEL"))
                    .setExternalId(readCell(row, headers, "来源单号或外部 ID", formatter));
                ImportParsingSupport.validateDraft(draft);
                drafts.add(draft);
            }
        }
        return drafts;
    }

    private String readCell(Row row, Map<String, Integer> headers, String header, DataFormatter formatter) {
        Integer index = headers.get(header);
        if (index == null) {
            return null;
        }
        Cell cell = row.getCell(index);
        return cell == null ? null : formatter.formatCellValue(cell).trim();
    }

    private BigDecimal parseDecimal(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private LocalDateTime parseDateTime(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value, DATE_TIME_FORMATTER);
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    private Integer parseInteger(String value, int defaultValue) {
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }

    private String defaultIfBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
