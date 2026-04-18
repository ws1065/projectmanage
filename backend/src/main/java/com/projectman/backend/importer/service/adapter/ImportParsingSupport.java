package com.projectman.backend.importer.service.adapter;

import com.projectman.backend.importer.model.ImportRowDraft;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

final class ImportParsingSupport {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ImportParsingSupport() {
    }

    static Map<String, Integer> readHeaders(Row headerRow, DataFormatter formatter) {
        Map<String, Integer> headers = new LinkedHashMap<>();
        if (headerRow == null) {
            return headers;
        }
        for (Cell cell : headerRow) {
            headers.put(formatter.formatCellValue(cell).trim(), cell.getColumnIndex());
        }
        return headers;
    }

    static boolean isRowEmpty(Row row, DataFormatter formatter) {
        for (Cell cell : row) {
            if (!formatter.formatCellValue(cell).trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    static void validateDraft(ImportRowDraft draft) {
        if (isBlank(draft.getProjectName())) {
            draft.getErrors().add("项目名称不能为空");
        }
        if (isBlank(draft.getIterationName())) {
            draft.getErrors().add("迭代/研究周期不能为空");
        }
        if (isBlank(draft.getRequirementTitle())) {
            draft.getErrors().add("Requirement 标题不能为空");
        }
        if (isBlank(draft.getRequirementType())) {
            draft.getErrors().add("Requirement 类型不能为空");
        }
        if (isBlank(draft.getTaskTitle())) {
            draft.getErrors().add("Task 标题不能为空");
        }
        if (isBlank(draft.getTaskType())) {
            draft.getErrors().add("Task 类型不能为空");
        }
        if (isBlank(draft.getAssignee())) {
            draft.getErrors().add("责任人不能为空");
        }
        if (draft.getEstimatedHours() == null) {
            draft.getErrors().add("预估工时不能为空且需为数字");
        }
        if (draft.getPlannedStartTime() == null || draft.getPlannedEndTime() == null) {
            draft.getErrors().add("计划开始/结束时间不能为空且需符合 yyyy-MM-dd HH:mm:ss");
        } else if (draft.getPlannedEndTime().isBefore(draft.getPlannedStartTime())) {
            draft.getErrors().add("计划结束时间不能早于开始时间");
        }
        draft.setValid(draft.getErrors().isEmpty());
    }

    static ImportRowDraft fromMap(int rowIndex, Map<String, Object> row) {
        return new ImportRowDraft()
            .setRowNumber(rowIndex)
            .setProjectName(asString(row.get("projectName")))
            .setIterationName(asString(row.get("iterationName")))
            .setRequirementTitle(asString(row.get("requirementTitle")))
            .setRequirementType(asString(row.get("requirementType")))
            .setTaskTitle(asString(row.get("taskTitle")))
            .setTaskType(asString(row.get("taskType")))
            .setAssignee(asString(row.get("assignee")))
            .setCollaboratorRole(asString(row.get("collaboratorRole")))
            .setEstimatedHours(parseDecimal(row.get("estimatedHours")))
            .setPlannedStartTime(parseDateTime(row.get("plannedStartTime")))
            .setPlannedEndTime(parseDateTime(row.get("plannedEndTime")))
            .setPriority(parseInteger(row.get("priority"), 3))
            .setDescription(asString(row.get("description")))
            .setSourceSystem(asString(row.get("sourceSystem")))
            .setExternalId(asString(row.get("externalId")));
    }

    private static String asString(Object value) {
        return value == null ? null : String.valueOf(value).trim();
    }

    private static BigDecimal parseDecimal(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(String.valueOf(value));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static LocalDateTime parseDateTime(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return LocalDateTime.parse(String.valueOf(value), DATE_TIME_FORMATTER);
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    private static Integer parseInteger(Object value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
