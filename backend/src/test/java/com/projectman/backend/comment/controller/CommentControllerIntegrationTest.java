package com.projectman.backend.comment.controller;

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
    "spring.datasource.url=jdbc:sqlite:./target/comment-controller-test.db",
    "spring.sql.init.mode=always"
})
class CommentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateRequirementCommentAndReflectInLifecycle() throws Exception {
        String payload = """
            {
              "entityType": "REQUIREMENT",
              "entityId": 10101,
              "content": "这是一条新的需求评论"
            }
            """;

        mockMvc.perform(post("/api/comments")
                .header("X-User-Id", "11")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.entityType").value("COMMENT"));

        mockMvc.perform(get("/api/requirements/10101/lifecycle"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].title").value("评论"));
    }

    @Test
    void shouldCreateTaskComment() throws Exception {
        String payload = """
            {
              "entityType": "TASK",
              "entityId": 5007,
              "content": "任务评论测试"
            }
            """;

        mockMvc.perform(post("/api/comments")
                .header("X-User-Id", "15")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.entityType").value("COMMENT"));
    }
}
