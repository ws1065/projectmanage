package com.projectman.backend.notification.controller;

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
    "spring.datasource.url=jdbc:sqlite:./target/notification-controller-test.db",
    "spring.sql.init.mode=always"
})
class NotificationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldListNotificationConfigs() throws Exception {
        mockMvc.perform(get("/api/notifications/configs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").isNotEmpty())
            .andExpect(jsonPath("$[0].configName").isNotEmpty());
    }

    @Test
    void shouldSaveNotificationConfig() throws Exception {
        String payload = """
            {
              "configName": "新增提醒配置",
              "channel": "EMAIL",
              "reminderLevel": "OWNER",
              "offsetUnit": "HOUR",
              "offsetValue": 6,
              "repeatEnabled": true,
              "repeatIntervalMinutes": 120,
              "scopeType": "ALL",
              "targetType": "TASK",
              "enabled": true
            }
            """;

        mockMvc.perform(post("/api/notifications/configs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.configName").value("新增提醒配置"));
    }

    @Test
    void shouldPreviewReminders() throws Exception {
        mockMvc.perform(get("/api/notifications/reminders/preview")
                .param("at", "2026-04-18 12:00:00"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").isNotEmpty())
            .andExpect(jsonPath("$[0].title").isNotEmpty());
    }

    @Test
    void shouldReturnNotificationChannelStatus() throws Exception {
        mockMvc.perform(get("/api/notifications/channels/status")
                .header("X-User-Id", "11"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].channel").isNotEmpty());
    }

    @Test
    void shouldVerifyNotificationChannel() throws Exception {
        mockMvc.perform(get("/api/notifications/channels/verify")
                .header("X-User-Id", "11")
                .param("channel", "EMAIL"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.channel").value("EMAIL"))
            .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void shouldDispatchReminders() throws Exception {
        mockMvc.perform(post("/api/notifications/reminders/dispatch")
                .param("at", "2026-04-18 12:00:00"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalCandidates").isNumber())
            .andExpect(jsonPath("$.dispatchedCount").isNumber())
            .andExpect(jsonPath("$.summary").isNotEmpty());
    }
}
