package com.projectman.backend.report.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:sqlite:./target/report-controller-test.db",
    "spring.sql.init.mode=always"
})
class ReportControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnBurndownReport() throws Exception {
        mockMvc.perform(get("/api/reports/burndown").param("scopeType", "ITERATION"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.scopeType").value("ITERATION"))
            .andExpect(jsonPath("$.records.length()").isNotEmpty())
            .andExpect(jsonPath("$.phases.length()").isNotEmpty());
    }

    @Test
    void shouldReturnRequirementLifecycle() throws Exception {
        mockMvc.perform(get("/api/requirements/10101/lifecycle"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.requirementId").value(10101))
            .andExpect(jsonPath("$.items.length()").isNotEmpty())
            .andExpect(jsonPath("$.focusTasks.length()").isNotEmpty());
    }

    @Test
    void shouldReturnTeamLoadSnapshot() throws Exception {
        mockMvc.perform(get("/api/reports/team-load")
                .param("scopeType", "ITERATION")
                .param("teamCode", "phoenix-core"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.teamCode").value("phoenix-core"))
            .andExpect(jsonPath("$.members.length()").isNotEmpty())
            .andExpect(jsonPath("$.calendar.length()").isNotEmpty());
    }

    @Test
    void shouldExportBurndownCsv() throws Exception {
        mockMvc.perform(get("/api/reports/export/burndown").param("scopeType", "ITERATION"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Disposition", containsString("burndown.csv")));
    }

    @Test
    void shouldExportTeamLoadCsv() throws Exception {
        mockMvc.perform(get("/api/reports/export/team-load")
                .param("scopeType", "ITERATION")
                .param("teamCode", "phoenix-core"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Disposition", containsString("team-load.csv")));
    }

    @Test
    void shouldExportTasksXlsx() throws Exception {
        mockMvc.perform(get("/api/reports/export/tasks")
                .param("requirementId", "10101")
                .param("format", "xlsx"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Disposition", containsString("tasks-summary.xlsx")))
            .andExpect(content().contentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
    }
}
