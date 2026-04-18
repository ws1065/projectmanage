package com.projectman.backend.importer.controller;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:sqlite:./target/import-controller-test.db",
    "spring.sql.init.mode=always"
})
class ImportControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldListAdapters() throws Exception {
        mockMvc.perform(get("/api/imports/adapters"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").isNotEmpty())
            .andExpect(jsonPath("$[0].sourceType").isNotEmpty());
    }

    @Test
    void shouldListImportBatches() throws Exception {
        mockMvc.perform(get("/api/imports/batches"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").isNotEmpty())
            .andExpect(jsonPath("$[0].batchNo").isNotEmpty());
    }

    @Test
    void shouldDownloadExcelTemplate() throws Exception {
        mockMvc.perform(get("/api/imports/template").param("sourceType", "EXCEL"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("excel-import-template.xlsx")));
    }

    @Test
    void shouldPreviewExcelImport() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "tasks.xlsx",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            buildExcelTemplate()
        );

        mockMvc.perform(multipart("/api/imports/preview")
                .file(file)
                .param("sourceType", "EXCEL"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sourceType").value("EXCEL"))
            .andExpect(jsonPath("$.validRows").value(1));
    }

    @Test
    void shouldExecuteGitImport() throws Exception {
        String json = """
            [
              {
                "projectName": "Phoenix",
                "iterationName": "Phoenix 2.4.0",
                "requirementTitle": "Git 导入的任务集合",
                "requirementType": "PRODUCT",
                "taskTitle": "Git 结构化导入任务",
                "taskType": "DEV_TASK",
                "assignee": "Ming",
                "collaboratorRole": "开发",
                "estimatedHours": 6,
                "plannedStartTime": "2026-04-21 09:00:00",
                "plannedEndTime": "2026-04-21 18:00:00",
                "priority": 2,
                "description": "来自 Git 导出的结构化任务",
                "sourceSystem": "GIT",
                "externalId": "git-task-001"
              }
            ]
            """;

        MockMultipartFile file = new MockMultipartFile(
            "file",
            "git.json",
            MediaType.APPLICATION_JSON_VALUE,
            json.getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/imports/execute")
                .file(file)
                .param("sourceType", "GIT")
                .param("operatorUserId", "11"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("SUCCESS"))
            .andExpect(jsonPath("$.successCount").value(1));
    }

    private byte[] buildExcelTemplate() throws Exception {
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
            row.createCell(14).setCellValue("excel-task-001");
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }
}
