package com.projectman.backend.team.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

    @Test
    void shouldReturnTeamOverview() throws Exception {
        mockMvc.perform(get("/api/teams/overview"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").isNotEmpty())
            .andExpect(jsonPath("$[0].teamName").isNotEmpty())
            .andExpect(jsonPath("$[0].members.length()").isNotEmpty());
    }
}
