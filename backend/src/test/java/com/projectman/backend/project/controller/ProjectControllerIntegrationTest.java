package com.projectman.backend.project.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:sqlite:./target/project-controller-test.db",
    "spring.sql.init.mode=always"
})
class ProjectControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldReturnProjectOverview() throws Exception {
        mockMvc.perform(get("/api/projects/overview"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").isNotEmpty())
            .andExpect(jsonPath("$[0].projectName").isNotEmpty())
            .andExpect(jsonPath("$[0].iterations.length()").isNotEmpty());
    }

    @Test
    void shouldCreateProjectAndIteration() throws Exception {
        String projectCode = "OPS-" + System.nanoTime();
        String projectPayload = """
            {
              "projectCode": "%s",
              "projectName": "Operations Hub",
              "teamId": 1,
              "ownerUserId": 11,
              "projectType": "PRODUCT",
              "status": "ACTIVE",
              "description": "项目新增测试",
              "plannedStartDate": "2026-04-20",
              "plannedEndDate": "2026-05-20"
            }
            """.formatted(projectCode);
        String projectResponse = mockMvc.perform(post("/api/projects")
                .header("X-User-Id", "11")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content(projectPayload))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.entityType").value("PROJECT"))
            .andReturn()
            .getResponse()
            .getContentAsString();
        JsonNode projectNode = objectMapper.readTree(projectResponse);
        long createdProjectId = projectNode.get("id").asLong();

        String iterationPayload = """
            {
              "projectId": %d,
              "iterationCode": "OPS-IT-%d",
              "iterationName": "Ops 0420",
              "iterationType": "ITERATION",
              "status": "PLANNED",
              "ownerUserId": 11,
              "plannedStartDate": "2026-04-20",
              "plannedEndDate": "2026-04-28",
              "description": "周期新增测试"
            }
            """.formatted(createdProjectId, System.nanoTime());
        mockMvc.perform(post("/api/projects/iterations")
                .header("X-User-Id", "11")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content(iterationPayload))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.entityType").value("ITERATION"));
    }
}
