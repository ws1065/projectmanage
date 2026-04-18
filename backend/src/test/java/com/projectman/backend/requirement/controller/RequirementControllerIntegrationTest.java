package com.projectman.backend.requirement.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:sqlite:./target/requirement-controller-test.db",
    "spring.sql.init.mode=always"
})
class RequirementControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldListRequirementSummaries() throws Exception {
        mockMvc.perform(get("/api/requirements").param("requirementType", "PRODUCT"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").isNotEmpty())
            .andExpect(jsonPath("$[0].title").isNotEmpty());
    }

    @Test
    void shouldCreateRequirementAsManager() throws Exception {
        String payload = """
            {
              "projectId": 1,
              "iterationId": 1001,
              "requirementType": "PRODUCT",
              "title": "新增管理需求",
              "description": "用于验证需求新增",
              "ownerUserId": 11,
              "currentPhase": "CREATED",
              "status": "CREATED",
              "priority": 2,
              "plannedStartTime": "2026-04-20 09:00:00",
              "plannedEndTime": "2026-04-22 18:00:00"
            }
            """;
        mockMvc.perform(post("/api/requirements")
                .header("X-User-Id", "11")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.entityType").value("REQUIREMENT"));
    }
}
