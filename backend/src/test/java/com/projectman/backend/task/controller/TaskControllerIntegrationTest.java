package com.projectman.backend.task.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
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
    "spring.datasource.url=jdbc:sqlite:./target/task-controller-test.db",
    "spring.sql.init.mode=always"
})
class TaskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldListTasks() throws Exception {
        mockMvc.perform(get("/api/tasks").param("requirementId", "10101"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").isNotEmpty())
            .andExpect(jsonPath("$[0].title").isNotEmpty());
    }

    @Test
    void shouldCreateAndUpdateTaskAsManager() throws Exception {
        String createPayload = """
            {
              "requirementId": 10101,
              "title": "任务新增测试",
              "description": "用于验证任务新增",
              "taskType": "DEV_TASK",
              "phase": "开发执行",
              "priority": 2,
              "assigneeUserId": 14,
              "reviewerUserId": 12,
              "estimatedHours": 6,
              "plannedStartTime": "2026-04-21 09:00:00",
              "plannedEndTime": "2026-04-21 18:00:00"
            }
            """;

        String createResponse = mockMvc.perform(post("/api/tasks")
                .header("X-User-Id", "11")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createPayload))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.entityType").value("TASK"))
            .andReturn()
            .getResponse()
            .getContentAsString();
        JsonNode node = objectMapper.readTree(createResponse);
        long taskId = node.get("id").asLong();

        String updatePayload = """
            {
              "requirementId": 10101,
              "title": "任务新增测试-更新",
              "description": "用于验证任务更新",
              "taskType": "DEV_TASK",
              "phase": "开发执行",
              "priority": 3,
              "assigneeUserId": 14,
              "reviewerUserId": 12,
              "estimatedHours": 8,
              "plannedStartTime": "2026-04-21 09:00:00",
              "plannedEndTime": "2026-04-22 18:00:00"
            }
            """;

        mockMvc.perform(put("/api/tasks/" + taskId)
                .header("X-User-Id", "11")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updatePayload))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("任务已更新"));
    }

    @Test
    void shouldStartAndCompleteTaskAsAssignee() throws Exception {
        String createPayload = """
            {
              "requirementId": 10101,
              "title": "任务流转测试",
              "description": "用于验证开始和完成",
              "taskType": "DEV_TASK",
              "phase": "开发执行",
              "priority": 2,
              "assigneeUserId": 15,
              "reviewerUserId": 12,
              "estimatedHours": 6,
              "plannedStartTime": "2026-04-21 09:00:00",
              "plannedEndTime": "2026-04-21 18:00:00"
            }
            """;

        String createResponse = mockMvc.perform(post("/api/tasks")
                .header("X-User-Id", "11")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createPayload))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.entityType").value("TASK"))
            .andReturn()
            .getResponse()
            .getContentAsString();
        JsonNode createdNode = objectMapper.readTree(createResponse);
        long taskId = createdNode.get("id").asLong();

        mockMvc.perform(post("/api/tasks/" + taskId + "/start")
                .header("X-User-Id", "15"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        String completePayload = """
            {
              "actualHours": 7.5
            }
            """;
        mockMvc.perform(post("/api/tasks/" + taskId + "/complete")
                .header("X-User-Id", "15")
                .contentType(MediaType.APPLICATION_JSON)
                .content(completePayload))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void shouldRejectTaskMutationWithoutPermission() throws Exception {
        String createPayload = """
            {
              "requirementId": 10101,
              "title": "无权限新增任务",
              "taskType": "DEV_TASK",
              "phase": "开发执行",
              "priority": 2,
              "assigneeUserId": 14,
              "estimatedHours": 4,
              "plannedStartTime": "2026-04-21 09:00:00",
              "plannedEndTime": "2026-04-21 18:00:00"
            }
            """;

        mockMvc.perform(post("/api/tasks")
                .header("X-User-Id", "14")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createPayload))
            .andExpect(status().isForbidden());
    }
}
