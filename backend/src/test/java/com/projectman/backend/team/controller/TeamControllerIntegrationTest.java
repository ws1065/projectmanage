package com.projectman.backend.team.controller;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:sqlite:./target/team-controller-test.db",
    "spring.sql.init.mode=always"
})
class TeamControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldReturnTeamOverview() throws Exception {
        mockMvc.perform(get("/api/teams/overview"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").isNotEmpty())
            .andExpect(jsonPath("$[0].teamName").isNotEmpty())
            .andExpect(jsonPath("$[0].members.length()").isNotEmpty());
    }

    @Test
    void shouldCreateAndUpdateTeamAsManager() throws Exception {
        String teamCode = "ops-" + System.nanoTime();
        String createPayload = """
            {
              "teamCode": "%s",
              "teamName": "运营协同组",
              "description": "用于验证团队新增"
            }
            """.formatted(teamCode);

        String createResponse = mockMvc.perform(post("/api/teams")
                .header("X-User-Id", "11")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content(createPayload))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.entityType").value("TEAM"))
            .andReturn()
            .getResponse()
            .getContentAsString();
        JsonNode node = objectMapper.readTree(createResponse);
        long createdTeamId = node.get("id").asLong();

        String updatePayload = """
            {
              "teamCode": "%s",
              "teamName": "运营协同组-更新",
              "description": "用于验证团队更新"
            }
            """.formatted(teamCode);

        mockMvc.perform(put("/api/teams/" + createdTeamId)
                .header("X-User-Id", "11")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content(updatePayload))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("团队已更新"));
    }

    @Test
    void shouldRejectTeamMutationWithoutPermission() throws Exception {
        String payload = """
            {
              "teamCode": "denied-team",
              "teamName": "无权限团队"
            }
            """;

        mockMvc.perform(post("/api/teams")
                .header("X-User-Id", "14")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isForbidden());
    }
}
