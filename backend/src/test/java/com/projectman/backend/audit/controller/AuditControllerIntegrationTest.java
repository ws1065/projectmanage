package com.projectman.backend.audit.controller;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:sqlite:./target/audit-controller-test.db",
    "spring.sql.init.mode=always"
})
class AuditControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnAuditLogs() throws Exception {
        mockMvc.perform(get("/api/audit/logs").param("entityType", "REQUIREMENT"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").isNotEmpty())
            .andExpect(jsonPath("$[0].entityType").value("REQUIREMENT"));
    }

    @Test
    void shouldExportAuditCsv() throws Exception {
        mockMvc.perform(get("/api/audit/export").param("entityType", "TASK"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Disposition", Matchers.containsString("audit-logs.csv")));
    }

    @Test
    void shouldFilterAuditLogsAndExportXlsx() throws Exception {
        mockMvc.perform(get("/api/audit/logs")
                .param("entityType", "TASK")
                .param("actionType", "OVERDUE")
                .param("dateFrom", "2026-04-17 00:00:00")
                .param("dateTo", "2026-04-18 23:59:59"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].actionType").value("OVERDUE"));

        mockMvc.perform(get("/api/audit/export")
                .param("entityType", "TASK")
                .param("format", "xlsx"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Disposition", Matchers.containsString("audit-logs.xlsx")));
    }
}
