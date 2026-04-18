package com.projectman.backend.session.controller;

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
    "spring.datasource.url=jdbc:sqlite:./target/session-controller-test.db",
    "spring.sql.init.mode=always"
})
class SessionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnCurrentSessionWithPermissions() throws Exception {
        mockMvc.perform(get("/api/session/me").header("X-User-Id", "11"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.displayName").value("Helen"))
            .andExpect(jsonPath("$.permissions.length()").isNotEmpty());
    }

    @Test
    void shouldReturnAvailableActors() throws Exception {
        mockMvc.perform(get("/api/session/actors"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").isNotEmpty())
            .andExpect(jsonPath("$[0].displayName").isNotEmpty());
    }
}
